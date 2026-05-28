import argparse
import copy
import itertools
from collections import defaultdict

import networkx as nx
from networkx.drawing.nx_pydot import read_dot, write_dot


class FoldedRegion:
    """
    Tracks nodes that were folded into another node via T2.

    When node splitting happens, the entire consumed region is duplicated.
    """

    def __init__(self, original):
        self.members = set([original])

    def absorb(self, other):
        self.members.update(other.members)

    def clone(self):
        x = FoldedRegion(None)
        x.members = set(self.members)
        return x


class CFGReducer:
    def __init__(self, graph):
        self.g = nx.DiGraph()

        # Copy graph explicitly
        for n, attrs in graph.nodes(data=True):
            self.g.add_node(str(n), **attrs)

        for u, v, attrs in graph.edges(data=True):
            self.g.add_edge(str(u), str(v), **attrs)

        self.folded = {}
        for n in self.g.nodes:
            self.folded[n] = FoldedRegion(n)

        self.clone_counter = itertools.count()

        self.stats = {
            "t1_self_loops_removed": 0,
            "t2_merges": 0,
            "t3_splits": 0,
            "nodes_cloned": 0,
        }

    # ============================================================
    # Dominators
    # ============================================================

    def entry_node(self):
        roots = [n for n in self.g.nodes if self.g.in_degree(n) == 0]
        if roots:
            return roots[0]

        # fallback
        return list(self.g.nodes)[0]

    def reachable_nodes(self):

        start = self.entry_node()

        reachable = set()

        stack = [start]

        while stack:

            n = stack.pop()

            if n in reachable:
                continue

            reachable.add(n)

            for succ in self.g.successors(n):
                stack.append(succ)

        return reachable


    def dominators(self):

        start = self.entry_node()

        reachable = self.reachable_nodes()

        subgraph = self.g.subgraph(reachable).copy()

        return nx.immediate_dominators(subgraph, start)


    def dominates(self, doms, a, b):

        if a == b:
            return True

        if b not in doms:
            return False

        current = b

        visited = set()

        while True:

            if current == a:
                return True

            if current in visited:
                return False

            visited.add(current)

            if current not in doms:
                return False

            parent = doms[current]

            if parent == current:
                return False

            current = parent

    # ============================================================
    # DFS Edge Classification
    # ============================================================

    def dfs_numbers(self):

        start = self.entry_node()

        preorder = {}
        postorder = {}

        visited = set()

        t = [0]

        def dfs(n):

            visited.add(n)

            preorder[n] = t[0]
            t[0] += 1

            for succ in self.g.successors(n):

                if succ not in visited:
                    dfs(succ)

            postorder[n] = t[0]
            t[0] += 1

        dfs(start)

        return preorder, postorder

    def is_reducible(self):

        doms = self.dominators()

        preorder, _ = self.dfs_numbers()

        for u, v in self.g.edges:

            # Ignore unreachable nodes
            if u not in preorder:
                continue

            if v not in preorder:
                continue

            # Retreating edge
            if preorder[v] <= preorder[u]:

                # Must be a back edge
                if not self.dominates(doms, v, u):
                    return False

        return True

    # ============================================================
    # T1
    # ============================================================

    def apply_t1(self):
        changed = False

        loops = [(u, v) for u, v in self.g.edges if u == v]

        for u, v in loops:
            self.g.remove_edge(u, v)
            self.stats["t1_self_loops_removed"] += 1
            changed = True

        return changed

    # ============================================================
    # T2
    # ============================================================

    def apply_t2(self):
        changed = False

        while True:
            local_change = False

            for n in list(self.g.nodes):
                preds = list(self.g.predecessors(n))

                if len(preds) != 1:
                    continue

                p = preds[0]

                if p == n:
                    continue

                succs = list(self.g.successors(p))

                if len(succs) != 1:
                    continue

                # Merge n into p
                for s in list(self.g.successors(n)):
                    if s != p:
                        self.g.add_edge(p, s)

                self.folded[p].absorb(self.folded[n])

                self.g.remove_node(n)
                del self.folded[n]

                self.stats["t2_merges"] += 1

                local_change = True
                changed = True
                break

            if not local_change:
                break

        return changed

    # ============================================================
    # SCC Utilities
    # ============================================================

    def irreducible_sccs(self):
        """
        An SCC is irreducible if it has multiple entries.
        """

        result = []

        for scc in nx.strongly_connected_components(self.g):
            if len(scc) <= 1:
                continue

            entries = set()

            for n in scc:
                for p in self.g.predecessors(n):
                    if p not in scc:
                        entries.add(n)

            if len(entries) > 1:
                result.append((set(scc), entries))

        return result

    # ============================================================
    # T3
    # ============================================================

    def apply_t3(self):
        """
        Classical node splitting for irreducible SCCs.

        IMPORTANT:
        We do NOT clone the entire SCC.

        We split ONE entry into the SCC by:

        1. Selecting an SCC with multiple entries
        2. Selecting one entry edge
        3. Cloning only the subregion reachable from that entry
           WITHOUT passing through another entry
        4. Redirecting the chosen entry edge to the clone

        This preserves the original loop structure while separating
        the multiple-entry SCC into single-entry regions.
        """

        irreducible = self.irreducible_sccs()

        if not irreducible:
            return False

        scc, entries = irreducible[0]

        entries = sorted(entries)

        # --------------------------------------------------------
        # Choose one entry to split
        # --------------------------------------------------------

        split_entry = entries[0]

        incoming = []

        for p in self.g.predecessors(split_entry):
            if p not in scc:
                incoming.append(p)

        if not incoming:
            return False

        redirect_pred = incoming[0]

        # --------------------------------------------------------
        # Compute split region
        # --------------------------------------------------------
        # Classical algorithm:
        # clone only nodes reachable from the chosen entry
        # without traversing another SCC entry.
        # --------------------------------------------------------

        region = set()
        worklist = [split_entry]

        while worklist:
            n = worklist.pop()

            if n in region:
                continue

            region.add(n)

            for succ in self.g.successors(n):

                if succ not in scc:
                    continue

                # Do not cross through OTHER entries
                if succ != split_entry and succ in entries:
                    continue

                worklist.append(succ)

        # --------------------------------------------------------
        # Clone region
        # --------------------------------------------------------

        clone_map = {}

        for n in region:

            clone_name = f"{n}_clone_{next(self.clone_counter)}"

            clone_map[n] = clone_name

            attrs = copy.deepcopy(self.g.nodes[n])

            self.g.add_node(clone_name, **attrs)

            self.folded[clone_name] = self.folded[n].clone()

            self.stats["nodes_cloned"] += 1

        # --------------------------------------------------------
        # Clone edges
        # --------------------------------------------------------

        for u in region:
            for v in self.g.successors(u):

                # Internal cloned edge
                if v in region:
                    self.g.add_edge(clone_map[u], clone_map[v])

                else:
                    # Exit edge back to original graph
                    self.g.add_edge(clone_map[u], v)

        # --------------------------------------------------------
        # Redirect ONLY ONE incoming entry edge
        # --------------------------------------------------------

        self.g.remove_edge(redirect_pred, split_entry)
        self.g.add_edge(redirect_pred, clone_map[split_entry])

        self.stats["t3_splits"] += 1

        return True

    # ============================================================
    # Full Reduction
    # ============================================================

    def reduce(self):
        while True:
            changed = False

            changed |= self.apply_t1()
            changed |= self.apply_t2()

            if self.is_reducible():
                break

            changed |= self.apply_t3()

            if self.is_reducible():
                break

            if not changed:
                break

    # ============================================================
    # Stats
    # ============================================================

    def statistics(self):
        scc_count = nx.number_strongly_connected_components(self.g)

        return {
            "nodes": self.g.number_of_nodes(),
            "edges": self.g.number_of_edges(),
            "sccs": scc_count,
            "reducible": self.is_reducible(),
            **self.stats,
        }


# ================================================================
# DOT Helpers
# ================================================================


def load_dot(path):
    return read_dot(path)


# ================================================================
# Main
# ================================================================


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("input")
    parser.add_argument("output")
    parser.add_argument("--stats-only", action="store_true")

    args = parser.parse_args()

    g = load_dot(args.input)

    reducer = CFGReducer(g)

    print("Original graph:")
    print(f"  Nodes: {reducer.g.number_of_nodes()}")
    print(f"  Edges: {reducer.g.number_of_edges()}")
    print(f"  Reducible: {reducer.is_reducible()}")
    print()

    reducer.reduce()

    stats = reducer.statistics()

    print("Reduced graph:")
    for k, v in stats.items():
        print(f"  {k}: {v}")

    if not args.stats_only:
        write_dot(reducer.g, args.output)
        print()
        print(f"Wrote transformed graph to: {args.output}")


if __name__ == "__main__":
    main()