import csv
import sys
from pathlib import Path
from collections import defaultdict
from statistics import mean

INPUT = Path("results/benchmark-results.csv")
OUTPUT_DIR = Path("results")

METRICS = [
    "compression_ratio",
    "space_saving_percent",
    "avg_compress_ms",
    "avg_decompress_ms",
]

def parse_file_name(filename):
    stem = Path(filename).stem
    parts = stem.split("_")

    size = parts[-1]
    group = "_".join(parts[:-1])

    return group, size


def load_results():
    if not INPUT.exists():
        raise FileNotFoundError(f"Không tìm thấy {INPUT}")

    with INPUT.open("r", encoding="utf-8", newline="") as file:
        rows = list(csv.DictReader(file))

    if len(rows) != 30:
        raise ValueError(f"Cần 30 dòng dữ liệu, hiện có {len(rows)}")

    for row in rows:
        if row["verified"].lower() != "true":
            raise ValueError(
                f"Dữ liệu chưa xác minh: {row['file']} - {row['algorithm']}"
            )

        row["algorithm"] = row["algorithm"].upper()
        row["group"], row["size"] = parse_file_name(row["file"])

        for metric in METRICS:
            row[metric] = float(row[metric])

    algorithms = {row["algorithm"] for row in rows}
    if algorithms != {"HUFFMAN", "LZW"}:
        raise ValueError(f"Thuật toán không hợp lệ: {algorithms}")

    return rows


def aggregate(rows, group_fields):
    buckets = defaultdict(list)

    for row in rows:
        key = tuple(row[field] for field in group_fields)
        buckets[key].append(row)

    results = []

    for key, items in sorted(buckets.items()):
        result = dict(zip(group_fields, key))
        result["sample_count"] = len(items)

        for metric in METRICS:
            result[f"mean_{metric}"] = mean(
                item[metric] for item in items
            )

        results.append(result)

    return results


def write_report(filename, rows):
    if not rows:
        return

    output = OUTPUT_DIR / filename
    columns = list(rows[0].keys())

    with output.open("w", encoding="utf-8", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=columns)
        writer.writeheader()

        for row in rows:
            formatted = {
                key: (
                    f"{value:.6f}"
                    if isinstance(value, float)
                    else value
                )
                for key, value in row.items()
            }
            writer.writerow(formatted)

    print(f"Created: {output}")


def main():
    rows = load_results()

    write_report(
        "summary-by-group.csv",
        aggregate(rows, ["group", "algorithm"]),
    )

    write_report(
        "summary-by-size.csv",
        aggregate(rows, ["size", "algorithm"]),
    )

    write_report(
        "summary-overall.csv",
        aggregate(rows, ["algorithm"]),
    )

    print("\nAnalysis complete.")
    print(f"Input rows: {len(rows)}")
    print("Verified: all rows")


if __name__ == "__main__":
    try:
        main()
    except Exception as error:
        print(f"ERROR: {error}", file=sys.stderr)
        sys.exit(1)
