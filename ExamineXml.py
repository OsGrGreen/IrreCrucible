import os
import csv
import xml.etree.ElementTree as ET
from collections import defaultdict
import sys

# -----------------------------
# Data model
# -----------------------------

class Node:
    def __init__(self, node_id, name):
        self.id = node_id
        self.name = name


class Graph:
    def __init__(self, name):
        self.name = name
        self.nodes = {}

    def add_node(self, node):
        self.nodes[node.id] = node

    def node_count(self):
        return len(self.nodes)


class Group:
    def __init__(self, method_name):
        self.method_name = method_name
        self.graphs = {}

    def add_graph(self, graph):
        self.graphs[graph.name] = graph


# -----------------------------
# Parsing
# -----------------------------

def get_property(properties_elem, name):
    if properties_elem is None:
        return None

    for p in properties_elem.findall("p"):
        if p.get("name") == name:
            return (p.text or "").strip()

    return None


def parse_graph(graph_elem):
    graph = Graph(graph_elem.get("name"))

    nodes_elem = graph_elem.find("nodes")
    if nodes_elem is None:
        return graph

    for node_elem in nodes_elem.findall("node"):
        node_id = node_elem.get("id")
        node_name = node_elem.get("name", "unknown")
        graph.add_node(Node(node_id, node_name))

    return graph

def parse_group(group_elem):
    props = group_elem.find("properties")

    method_name = get_property(props, "name")
    osr_value = get_property(props, "osr")

    # Skip OSR compilations
    if osr_value is not None:
        return None

    group = Group(method_name)

    wanted_phases = {"After Parsing", "Final Code"}

    for graph_elem in group_elem.findall("graph"):
        graph_name = graph_elem.get("name")

        if graph_name not in wanted_phases:
            continue

        group.add_graph(parse_graph(graph_elem))

    return group



def fix_truncated_xml(filename):
    with open(filename, "r", encoding="utf-8") as f:
        content = f.read()

    if not content.strip().endswith("</graphDocument>"):
        content += "\n</graphDocument>\n"

    return content


def parse_file(xml_file):
    content = fix_truncated_xml(xml_file)
    root = ET.fromstring(content)

    groups = []
    for group_elem in root.findall(".//group"):
        group = parse_group(group_elem)
        if group is not None:
            groups.append(group)

    return groups


# -----------------------------
# Analysis
# -----------------------------

def diff_graphs(graph_a, graph_b):
    ids_a = set(graph_a.nodes.keys())
    ids_b = set(graph_b.nodes.keys())

    added = ids_b - ids_a
    removed = ids_a - ids_b

    return len(added), len(removed)


def should_skip(method_name):
    if not method_name:
        return True

    return "[OSR]" in method_name or "GetXMLFiles" in method_name


# -----------------------------
# Main
# -----------------------------

def main():
    directory = sys.argv[1]
    output_csv = "results.csv"

    with open(output_csv, "w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)

        writer.writerow([
            "File",
            "Method",
            "After Parsing Nodes",
            "Final Code Nodes",
            "Added Nodes",
            "Removed Nodes"
        ])

        count = 0

        for filename in os.listdir(directory):
            if not filename.lower().endswith(".xml"):
                continue
            filepath = os.path.join(directory, filename)

            try:
                groups = parse_file(filepath)
            except Exception as e:
                print(f"Failed parsing {filename}: {e}")
                continue
            print(f"Doing: {filename}")
            for group in groups:
                if should_skip(group.method_name):
                    continue

                g1 = group.graphs.get("After Parsing")
                g2 = group.graphs.get("Final Code")

                parsing_nodes = g1.node_count() if g1 else ""
                final_nodes = g2.node_count() if g2 else ""

                added = ""
                removed = ""

                if g1 and g2:
                    added, removed = diff_graphs(g1, g2)

                writer.writerow([
                    filename,
                    group.method_name,
                    parsing_nodes,
                    final_nodes,
                    added,
                    removed
                ])

                count += 1

                if count % 1000 == 0:
                    print(f"{count} rows written...")

    print(f"Finished. Wrote {count} rows to {output_csv}")

if __name__ == "__main__":
    main()

