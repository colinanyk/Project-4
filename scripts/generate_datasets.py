#!/usr/bin/env python3
"""Generate and validate the 80 Monopoly simulation datasets."""

import argparse
import csv
import io
from decimal import Decimal
from pathlib import Path
import subprocess
import tempfile


TURN_COUNTS = (1_000, 10_000, 100_000, 1_000_000)
FIELDS = ("strategy", "run", "turns", "seed", "square", "landings", "percentage")
REPOSITORY = Path(__file__).resolve().parents[1]


def validate(rows, strategy, turns, run):
    """Require all 40 squares, consistent metadata, and exact totals."""
    if len(rows) != 40:
        raise ValueError(f"{strategy}/{turns}/run {run}: expected 40 rows")
    seeds = set()
    counts = 0
    percentages = Decimal(0)
    for square, row in enumerate(rows):
        if (
            row["strategy"] != strategy
            or int(row["turns"]) != turns
            or int(row["run"]) != run
            or int(row["square"]) != square
        ):
            raise ValueError(f"{strategy}/{turns}/run {run}: invalid row metadata")
        seeds.add(int(row["seed"]))
        count = int(row["landings"])
        percentage = Decimal(row["percentage"])
        if count < 0 or percentage != Decimal(count) * 100 / turns:
            raise ValueError(f"{strategy}/{turns}/run {run}: invalid percentage")
        counts += count
        percentages += percentage
    if len(seeds) != 1 or counts != turns or percentages != 100:
        raise ValueError(f"{strategy}/{turns}/run {run}: invalid seed or totals")
    return next(iter(seeds))


def generate(output, overwrite):
    targets = [
        output / f"strategy-{strategy.lower()}" / f"{strategy}_{turns}_run_{run:02d}.csv"
        for strategy in ("A", "B")
        for turns in TURN_COUNTS
        for run in range(1, 11)
    ]
    if not overwrite:
        existing = next((path for path in targets if path.exists()), None)
        if existing is not None:
            raise FileExistsError(f"{existing} exists; use --overwrite to regenerate")

    sources = sorted((REPOSITORY / "src" / "Monolopy").glob("*.java"))
    if not sources:
        raise FileNotFoundError("No Java sources found in src/Monolopy")

    seen_seeds = set()
    with tempfile.TemporaryDirectory(prefix="monopoly-build-") as build:
        subprocess.run(
            ["javac", "-Xlint:all", "-d", build, *(str(path) for path in sources)],
            check=True,
        )
        for strategy in ("A", "B"):
            for index, turns in enumerate(TURN_COUNTS):
                batch_seed = 2_026_120_601 + index + (10 if strategy == "B" else 0)
                completed = subprocess.run(
                    [
                        "java", "-cp", build, "Monolopy.SimulationRunner",
                        strategy, str(turns), "10", str(batch_seed),
                    ],
                    check=True,
                    capture_output=True,
                    text=True,
                )
                reader = csv.DictReader(io.StringIO(completed.stdout))
                if reader.fieldnames != list(FIELDS):
                    raise ValueError("Unexpected SimulationRunner CSV header")
                rows = list(reader)
                if len(rows) != 400:
                    raise ValueError(f"{strategy}/{turns}: expected 400 rows")
                datasets = []
                for run in range(1, 11):
                    dataset = [row for row in rows if int(row["run"]) == run]
                    seed = validate(dataset, strategy, turns, run)
                    if seed in seen_seeds:
                        raise ValueError(f"Duplicate run seed: {seed}")
                    seen_seeds.add(seed)
                    datasets.append(dataset)
                directory = output / f"strategy-{strategy.lower()}"
                directory.mkdir(parents=True, exist_ok=True)
                for run, dataset in enumerate(datasets, start=1):
                    path = directory / f"{strategy}_{turns}_run_{run:02d}.csv"
                    with path.open("w", newline="", encoding="utf-8") as stream:
                        writer = csv.DictWriter(stream, fieldnames=FIELDS)
                        writer.writeheader()
                        writer.writerows(dataset)
                    with path.open(newline="", encoding="utf-8") as stream:
                        validate(list(csv.DictReader(stream)), strategy, turns, run)
                print(f"Saved 10 validated Strategy {strategy} datasets at {turns:,} turns.")
    print(f"Saved 80 datasets (3,200 square rows) in {output}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--output", type=Path, default=REPOSITORY / "data",
        help="Dataset directory (default: repository data directory).",
    )
    parser.add_argument(
        "--overwrite", action="store_true",
        help="Replace existing named dataset CSVs; other files are left untouched.",
    )
    args = parser.parse_args()
    generate(args.output.resolve(), args.overwrite)


if __name__ == "__main__":
    main()
