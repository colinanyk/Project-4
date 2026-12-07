#!/usr/bin/env python3
"""Create an SVG comparing the million-turn averages for both jail strategies."""

import csv
from decimal import Decimal
from html import escape
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
COLORS = {"A": "#2563eb", "B": "#ea580c"}


def main():
    with (ROOT / "data/summary.csv").open(newline="", encoding="utf-8") as stream:
        rows = list(csv.DictReader(stream))
    groups = {}
    for strategy in ("A", "B"):
        selected = [
            row for row in rows
            if row["strategy"] == strategy and row["turns"] == "1000000"
        ]
        if len(selected) != 40 or sorted(int(row["square"]) for row in selected) != list(range(40)):
            raise ValueError(f"Expected 40 million-turn averages for Strategy {strategy}")
        values = {}
        for row in selected:
            square = int(row["square"])
            value = Decimal(row["average_percentage"])
            counts = []
            for run in range(1, 11):
                path = ROOT / f"data/strategy-{strategy.lower()}/{strategy}_1000000_run_{run:02d}.csv"
                with path.open(newline="", encoding="utf-8") as stream:
                    source = list(csv.DictReader(stream))
                if len(source) != 40 or int(source[square]["square"]) != square:
                    raise ValueError(f"Invalid source dataset: {path}")
                counts.append(int(source[square]["landings"]))
            if value != Decimal(sum(counts)) * 100 / 10_000_000:
                raise ValueError(f"Average does not match raw datasets: {strategy}/{square}")
            if not value.is_finite() or not 0 <= value <= 100:
                raise ValueError("Invalid chart percentage")
            values[square] = (row["name"], value)
        if sum(value for _, value in values.values()) != 100:
            raise ValueError("Strategy percentages must sum to 100")
        groups[strategy] = values

    left, top, scale, row_height = 260, 125, 50, 36
    parts = [
        '<svg xmlns="http://www.w3.org/2000/svg" width="1100" height="1660" viewBox="0 0 1100 1660" role="img" aria-labelledby="title description">',
        '<title id="title">Million-turn Monopoly landing percentages</title>',
        '<desc id="description">Grouped horizontal bars for all 40 squares. Blue is Strategy A; orange is Strategy B. Each bar is the average of ten independent million-turn runs.</desc>',
        '<rect width="1100" height="1660" fill="white"/>',
        '<g font-family="Arial, sans-serif" fill="#111827">',
        '<text x="30" y="35" font-size="24">Monopoly: one-million-turn landing percentages</text>',
        '<text x="30" y="62" font-size="15">Mean of 10 independent runs per strategy; one final position counted per turn</text>',
    ]
    for strategy, x in (("A", 30), ("B", 215)):
        parts.append(f'<rect x="{x}" y="80" width="16" height="12" fill="{COLORS[strategy]}"/>')
        parts.append(f'<text x="{x + 24}" y="91" font-size="14">Strategy {strategy}</text>')
    for tick in range(0, 17, 2):
        x = left + tick * scale
        parts.append(f'<line x1="{x}" y1="110" x2="{x}" y2="1565" stroke="#e5e7eb"/>')
        parts.append(f'<text x="{x}" y="115" text-anchor="middle" font-size="12">{tick}%</text>')
    for square in range(40):
        y = top + square * row_height
        name = groups["A"][square][0]
        if name != groups["B"][square][0]:
            raise ValueError("Strategy square names differ")
        parts.append(f'<text x="{left - 10}" y="{y + 17}" text-anchor="end" font-size="12">{square}: {escape(name)}</text>')
        for strategy, offset in (("A", 0), ("B", 15)):
            value = groups[strategy][square][1]
            width = float(value) * scale
            parts.append(
                f'<rect x="{left}" y="{y + offset}" width="{width:.6f}" height="12" fill="{COLORS[strategy]}">'
                f'<title>Strategy {strategy}, {escape(name)}: {value:.6f}%</title></rect>'
            )
            parts.append(f'<text x="{left + width + 4:.6f}" y="{y + offset + 10}" font-size="10">{value:.3f}%</text>')
    parts.extend([
        '<text x="30" y="1600" font-size="13">Source: project-generated datasets, data/strategy-a and data/strategy-b; averages in data/summary.csv.</text>',
        '<text x="30" y="1625" font-size="13">Jail includes Just Visiting and jailed turns. Go To Jail is zero because its effect resolves before counting.</text>',
        '</g></svg>',
    ])
    output = ROOT / "data/million-turn-comparison.svg"
    output.write_text("\n".join(parts) + "\n", encoding="utf-8")
    print(f"Saved {output}: 80 bars verified against 20 raw datasets.")


if __name__ == "__main__":
    main()
