"""Escribe assets/highcraft/items/*.json (Minecraft 1.21.4+).

Desde 1.21.4 cada item necesita una "definicion de item" que dice que modelo
usar. Los "overrides" de los modelos viejos ya no existen: aqui se traducen a
condiciones de vanilla, sin codigo en el mod:

- porros: ``minecraft:using_item`` (antes la propiedad ``highcraft:in_use``)
- pipa: ``minecraft:component`` sobre ``highcraft:loaded_tier`` (antes
  ``highcraft:pipe_load``)

Uso: ``python scripts/gen_item_definitions.py`` desde la raiz del proyecto.
Lee los modelos de ``models/item`` para saber que items hay.
"""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "common" / "src" / "main" / "resources" / "assets" / "highcraft"
MODELS = ASSETS / "models" / "item"
ITEMS = ASSETS / "items"

# Calidades en el orden del enum CannabisTier (el componente guarda el ordinal).
TIERS = ["normal", "premium", "primo", "legendary"]


def model(name: str) -> dict:
    return {"type": "minecraft:model", "model": f"highcraft:item/{name}"}


def joint(name: str) -> dict:
    return {
        "model": {
            "type": "minecraft:condition",
            "property": "minecraft:using_item",
            "on_true": model(f"{name}_in_use"),
            "on_false": model(name),
        }
    }


def pipe() -> dict:
    return {
        "model": {
            "type": "minecraft:select",
            "property": "minecraft:component",
            "component": "highcraft:loaded_tier",
            "cases": [
                {"when": index, "model": model(f"wood_pipe_loaded_{tier}")}
                for index, tier in enumerate(TIERS)
            ],
            "fallback": model("wood_pipe"),
        }
    }


def definitions() -> dict[str, dict]:
    result: dict[str, dict] = {}
    for path in sorted(MODELS.glob("*.json")):
        name = path.stem
        if name.endswith("_in_use") or name.startswith("wood_pipe_loaded_"):
            continue  # Variantes: las elige la definicion del item principal.
        if (MODELS / f"{name}_in_use.json").exists():
            result[name] = joint(name)
        elif name == "wood_pipe":
            result[name] = pipe()
        else:
            result[name] = {"model": model(name)}
    return result


def main() -> None:
    ITEMS.mkdir(parents=True, exist_ok=True)
    defs = definitions()
    for name, data in defs.items():
        (ITEMS / f"{name}.json").write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")
    print(f"{len(defs)} definiciones en {ITEMS.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
