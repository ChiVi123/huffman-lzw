import csv
from pathlib import Path

import matplotlib.pyplot as plt
import numpy as np

RESULTS = Path("results")
FIGURES = RESULTS / "figures"

FIGURES.mkdir(parents=True, exist_ok=True)


def load_csv(filename):
    path = RESULTS / filename
    with path.open("r", encoding="utf-8", newline="") as file:
        return list(csv.DictReader(file))


def grouped_bar(ax, labels, huffman, lzw, title, ylabel):
    x = np.arange(len(labels))
    width = 0.35

    ax.bar(x - width / 2, huffman, width, label="Huffman")
    ax.bar(x + width / 2, lzw, width, label="LZW")

    ax.set_title(title)
    ax.set_ylabel(ylabel)
    ax.set_xticks(x)
    ax.set_xticklabels(labels)
    ax.legend()
    ax.grid(axis="y", alpha=0.3)


def plot_ratio_by_group():
    rows = load_csv("summary-by-group.csv")
    groups = ["binary", "random", "repeated", "structured", "text"]

    huffman = []
    lzw = []

    for group in groups:
        for algorithm, target in [
            ("HUFFMAN", huffman),
            ("LZW", lzw),
        ]:
            row = next(
                r for r in rows
                if r["group"] == group
                and r["algorithm"] == algorithm
            )
            target.append(float(row["mean_compression_ratio"]) * 100)

    fig, ax = plt.subplots(figsize=(10, 6))
    grouped_bar(
        ax, groups, huffman, lzw,
        "Compression Ratio by Data Type",
        "Compressed size / Original size (%)",
    )
    fig.tight_layout()
    fig.savefig(FIGURES / "compression-ratio-by-group.png", dpi=150)
    plt.close(fig)


def plot_ratio_by_size():
    rows = load_csv("summary-by-size.csv")
    sizes = ["10kb", "100kb", "1mb"]

    huffman = []
    lzw = []

    for size in sizes:
        for algorithm, target in [
            ("HUFFMAN", huffman),
            ("LZW", lzw),
        ]:
            row = next(
                r for r in rows
                if r["size"] == size
                and r["algorithm"] == algorithm
            )
            target.append(float(row["mean_compression_ratio"]) * 100)

    fig, ax = plt.subplots(figsize=(9, 6))
    grouped_bar(
        ax, sizes, huffman, lzw,
        "Compression Ratio by File Size",
        "Compressed size / Original size (%)",
    )
    fig.tight_layout()
    fig.savefig(FIGURES / "compression-ratio-by-size.png", dpi=150)
    plt.close(fig)


def plot_time_by_group(metric, title, filename, ylabel):
    rows = load_csv("summary-by-group.csv")
    groups = ["binary", "random", "repeated", "structured", "text"]

    huffman = []
    lzw = []

    column = f"mean_{metric}"

    for group in groups:
        for algorithm, target in [
            ("HUFFMAN", huffman),
            ("LZW", lzw),
        ]:
            row = next(
                r for r in rows
                if r["group"] == group
                and r["algorithm"] == algorithm
            )
            target.append(float(row[column]))

    fig, ax = plt.subplots(figsize=(10, 6))
    grouped_bar(ax, groups, huffman, lzw, title, ylabel)
    fig.tight_layout()
    fig.savefig(FIGURES / filename, dpi=150)
    plt.close(fig)


def main():
    plot_ratio_by_group()
    plot_ratio_by_size()

    plot_time_by_group(
        "avg_compress_ms",
        "Compression Time by Data Type",
        "compression-time-by-group.png",
        "Average compression time (ms)",
    )

    plot_time_by_group(
        "avg_decompress_ms",
        "Decompression Time by Data Type",
        "decompression-time-by-group.png",
        "Average decompression time (ms)",
    )

    print("Plot generation complete.")
    for path in sorted(FIGURES.glob("*.png")):
        print(f"Created: {path}")


if __name__ == "__main__":
    main()
