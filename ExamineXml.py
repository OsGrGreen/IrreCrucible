import os
import csv
import xml.etree.ElementTree as ET
from collections import defaultdict
import sys
import re

def normalize_loop_phase(name):
    """
    Convert:
      Before Iter GVN 4
      After Iter GVN 4
      After Iter GVN Step 2: 38 ConI

    into:
      Iter GVN 4
    """
    name = re.sub(r"^(Before|After)\s+", "", name)
    name = re.sub(r"\s+Step.*$", "", name)
    return name.strip()



def count_between(phases, start_name, end_name):
    active = False
    count = 0

    for p in phases:
        if p == start_name:
            active = True
            continue

        if p == end_name:
            break

        if active:
            count += 1

    return count

def count_loop_opts(phases):
    active = False
    seen = set()

    for p in phases:
        if p == "Before Loop Optimizations":
            active = True
            continue

        if p == "After Loop Optimizations":
            break

        if active:
            norm = normalize_loop_phase(p)
            seen.add(norm)

    return len(seen)

# -----------------------------
# Data model
# -----------------------------


class Group:
    def __init__(self, method_name):
        self.method_name = method_name
        self.graph_order = []

    def add_phase(self, phase_name):
        self.graph_order.append(phase_name)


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



def parse_group(group_elem):
    props = group_elem.find("properties")

    method_name = get_property(props, "name")
    osr_value = get_property(props, "osr")

    if osr_value is not None:
        return None

    group = Group(method_name)

    for graph_elem in group_elem.findall("graph"):
        phase_name = graph_elem.get("name")
        if phase_name:
            group.add_phase(phase_name)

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
            "Total Optimize Phases",
            "Loop Optimization Phases"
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

                phases = group.graph_order

                total_phases = count_between(
                    phases,
                    "After Parsing",
                    "Optimize Finished"
                )

                loop_phases = count_loop_opts(phases)

                writer.writerow([
                    filename,
                    group.method_name,
                    total_phases,
                    loop_phases
                ])

                count += 1

                if count % 1000 == 0:
                    print(f"{count} rows written...")

    print(f"Finished. Wrote {count} rows to {output_csv}")

if __name__ == "__main__":
    main()

