"""Escribe los trueques del aldeano traficante como datos (Minecraft 26.x).

Desde 26.1 los trueques no se registran por codigo: cada uno es un archivo
``villager_trade``, un tag por nivel los agrupa y un ``trade_set`` por nivel dice
cuantos ofrece el aldeano. La profesion (ModVillagers) apunta a
``highcraft:cannabis_trader/level_N``.

Son los mismos trueques que ModTrades en 1.21.x. Como alli, el aldeano ofrece
2 al azar de cada nivel.

Uso: ``python scripts/gen_trades.py`` desde la raiz del proyecto.
"""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "common" / "src" / "main" / "resources" / "data" / "highcraft"
PROFESSION = "cannabis_trader"
TRADES_PER_LEVEL = 2
# Mismo multiplicador de precio que MerchantOffer en 1.21.x.
REPUTATION_DISCOUNT = 0.05

# (nivel, lo que pide, cantidad, lo que da, cantidad, usos, experiencia)
TRADES = [
    (1, "highcraft:marijuana_leaves", 12, "minecraft:emerald", 1, 16, 2),
    (1, "minecraft:emerald", 1, "highcraft:cannabis_seed", 3, 12, 2),
    (2, "highcraft:dried_marijuana", 8, "minecraft:emerald", 1, 16, 5),
    (2, "minecraft:emerald", 4, "highcraft:drying_rack", 1, 6, 5),
    (3, "highcraft:premium_marijuana_leaves", 6, "minecraft:emerald", 1, 12, 10),
    (3, "minecraft:emerald", 12, "highcraft:bong", 1, 4, 10),
    (3, "minecraft:emerald", 3, "highcraft:weed_joint", 2, 8, 10),
    (4, "highcraft:primo_marijuana_leaves", 4, "minecraft:emerald", 2, 8, 15),
    (4, "minecraft:emerald", 16, "highcraft:grow_lamp", 1, 3, 15),
    (4, "minecraft:emerald", 6, "highcraft:premium_joint", 1, 6, 15),
    (5, "highcraft:legendary_marijuana_leaves", 2, "minecraft:emerald", 8, 4, 30),
    (5, "minecraft:emerald", 24, "highcraft:primo_joint", 1, 3, 30),
    (5, "minecraft:emerald", 40, "highcraft:legendary_cannabis_brownie", 1, 2, 30),
]


def write(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def stack(item_id: str, count: int) -> dict:
    result: dict = {"id": item_id}
    if count != 1:
        result["count"] = count
    return result


def main() -> None:
    by_level: dict[int, list[str]] = {}
    for level, wants, wants_count, gives, gives_count, uses, xp in TRADES:
        name = f"{wants.split(':')[1]}_{gives.split(':')[1]}"
        trade_id = f"{PROFESSION}/{level}/{name}"
        write(DATA / "villager_trade" / f"{trade_id}.json", {
            "gives": stack(gives, gives_count),
            "max_uses": uses,
            "reputation_discount": REPUTATION_DISCOUNT,
            # Enteros: 26.3+ usa proveedores enteros y 26.1-26.2 los leen como float.
            "wants": {"count": wants_count, "id": wants},
            "xp": xp,
        })
        by_level.setdefault(level, []).append(f"highcraft:{trade_id}")

    for level, ids in sorted(by_level.items()):
        tag = DATA / "tags" / "villager_trade" / PROFESSION / f"level_{level}.json"
        write(tag, {"values": ids})
        write(DATA / "trade_set" / PROFESSION / f"level_{level}.json", {
            "amount": min(TRADES_PER_LEVEL, len(ids)),
            "random_sequence": f"highcraft:trade_set/{PROFESSION}/level_{level}",
            "trades": f"#highcraft:{PROFESSION}/level_{level}",
        })
    print(f"{len(TRADES)} trueques en {len(by_level)} niveles")


if __name__ == "__main__":
    main()
