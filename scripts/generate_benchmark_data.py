#!/usr/bin/env python3
"""Generate a deterministic 15-file dataset for Huffman/LZW benchmarks.

Usage:
    python scripts/generate_benchmark_data.py
    python scripts/generate_benchmark_data.py --output-dir data/benchmark
"""
from __future__ import annotations

import argparse
import csv
import io
import random
from pathlib import Path

SIZES = {
    "10kb": 10 * 1024,
    "100kb": 100 * 1024,
    "1mb": 1024 * 1024,
}
TEXT_PARAGRAPHS = [
    "Data compression reduces the number of bits required to represent information. ",
    "Huffman coding assigns shorter codes to frequent symbols and longer codes to rare symbols. ",
    "LZW builds a dictionary of recurring sequences while processing the input stream. ",
    "A fair experiment measures complete encoded files and verifies every decoded result. ",
    "Different data distributions can produce very different compression performance. ",
    "The benchmark records file size, compression time, decompression time, and correctness. ",
]
REPEATED_PATTERN = (
    b"HUFFMAN-LZW|compression|compression|algorithm|dictionary|"
    b"HUFFMAN-LZW|compression|compression|algorithm|dictionary|"
)


def exact_utf8(text: str, size: int) -> bytes:
    """Return valid UTF-8 with exactly size bytes."""
    raw = (text * (size // max(1, len(text.encode("utf-8"))) + 2)).encode("utf-8")
    raw = raw[:size]
    while True:
        try:
            raw.decode("utf-8")
            return raw
        except UnicodeDecodeError:
            raw = raw[:-1]


def make_text(size: int) -> bytes:
    text = " ".join(TEXT_PARAGRAPHS)
    return exact_utf8(text, size)


def make_repeated(size: int) -> bytes:
    return (REPEATED_PATTERN * (size // len(REPEATED_PATTERN) + 1))[:size]


def make_structured(size: int) -> bytes:
    """Create valid UTF-8 CSV whose byte size is exactly the requested size."""
    output = io.StringIO(newline="")
    writer = csv.writer(output, lineterminator="\n")
    writer.writerow(["record_id", "category", "description", "value"])
    index = 0
    while True:
        row = [str(index), f"group_{index % 8}", f"sample item {index}", str((index * 37) % 10000)]
        buffer = io.StringIO(newline="")
        csv.writer(buffer, lineterminator="\n").writerow(row)
        encoded = buffer.getvalue().encode("utf-8")
        current = output.getvalue().encode("utf-8")
        if len(current) + len(encoded) > size:
            break
        writer.writerow(row)
        index += 1

    current = output.getvalue().encode("utf-8")
    remaining = size - len(current)
    if remaining:
        # A final CSV record with a padded final field keeps the file parseable.
        prefix = f"{index},padding,final record,"
        suffix = "\n"
        padding_length = remaining - len(prefix.encode("utf-8")) - len(suffix.encode("utf-8"))
        if padding_length >= 0:
            output.write(prefix + ("x" * padding_length) + suffix)
        else:
            # The remaining bytes are too small for another record; extend the
            # final field of the preceding record without changing CSV syntax.
            base = current[:-1]
            output = io.StringIO(newline="")
            output.write(base.decode("utf-8") + (" " * remaining) + "\n")
    result = output.getvalue().encode("utf-8")
    if len(result) != size:
        raise RuntimeError(f"CSV size mismatch: expected {size}, got {len(result)}")
    return result


def make_binary(size: int) -> bytes:
    pattern = bytes([0, 1, 2, 3, 0, 1, 2, 3, 255, 254, 253, 252, 255, 254, 253, 252])
    return (pattern * (size // len(pattern) + 1))[:size]


def make_random(size: int, seed: int) -> bytes:
    return random.Random(seed).randbytes(size)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output-dir", type=Path, default=Path("data/benchmark"))
    args = parser.parse_args()

    generators = {
        "text": lambda n, seed: make_text(n),
        "repeated": lambda n, seed: make_repeated(n),
        "structured": lambda n, seed: make_structured(n),
        "binary": lambda n, seed: make_binary(n),
        "random": make_random,
    }
    args.output_dir.mkdir(parents=True, exist_ok=True)

    created = []
    for category, generator in generators.items():
        for size_name, byte_count in SIZES.items():
            path = args.output_dir / f"{category}_{size_name}.dat"
            payload = generator(byte_count, 20261201)
            if len(payload) != byte_count:
                raise RuntimeError(f"{path}: expected {byte_count} bytes, got {len(payload)}")
            path.write_bytes(payload)
            created.append(path)

    print(f"Created {len(created)} benchmark files in {args.output_dir}")
    for path in created:
        print(f"{path}: {path.stat().st_size} bytes")


if __name__ == "__main__":
    main()
