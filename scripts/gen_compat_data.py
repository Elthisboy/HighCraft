"""Datos para otros mods: tags comunes (c:) y recetas de Farmer's Delight y Create.

Todo es opcional: las tags c: solo las lee quien las use, y las recetas del
fogon de Farmer's Delight llevan condiciones de carga para Fabric y NeoForge,
asi que sin el mod no se cargan ni dan error.

Uso: python scripts/gen_compat_data.py  (escribe en common/src/main/resources/data)
"""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "common" / "src" / "main" / "resources" / "data"
TIERS = ("", "premium_", "primo_", "legendary_")
FD = "farmersdelight"
CREATE = "create"


def item(name: str) -> str:
    return f"highcraft:{name}"


def ing(name: str) -> dict:
    """Ingrediente en el formato de 1.21.1 ({"item"} o {"tag"})."""
    return {"tag": name[1:]} if name.startswith("#") else {"item": name}


def write(path: Path, payload: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8", newline="\n")


def tag(values: list[str]) -> dict:
    return {"replace": False, "values": values}


def only_with(mod: str, recipe: dict) -> dict:
    """La receta solo se carga si el mod esta (claves de los dos loaders)."""
    return {
        "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": [mod]}],
        "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": mod}],
        **recipe,
    }


def tags() -> None:
    items = DATA / "c" / "tags" / "item"
    leaves = [item(f"{t}marijuana_leaves") for t in TIERS]
    write(items / "crops" / "cannabis.json", tag(leaves))
    write(items / "crops.json", tag(["#c:crops/cannabis"]))
    write(items / "seeds" / "cannabis.json", tag([item("cannabis_seed")]))
    write(items / "seeds.json", tag(["#c:seeds/cannabis"]))
    write(items / "foods" / "cookie.json", tag([item(f"{t}cannabis_cookie") for t in TIERS]))
    brownies = [item(f"{t}cannabis_brownie") for t in TIERS]
    write(items / "foods.json", tag(["#c:foods/cookie", *brownies]))


def farmers_delight() -> None:
    recipes = DATA / "highcraft" / "recipe" / "compat" / FD
    for t in TIERS:
        # Mantequilla en la olla: hierba seca y leche, como el caldero pero sin agua.
        write(recipes / f"{t}cannabis_butter.json", only_with(FD, {
            "type": f"{FD}:cooking",
            "cookingtime": 200,
            "experience": 0.35,
            "ingredients": [ing(item(f"{t}dried_marijuana")), ing("#c:drinks/milk")],
            "recipe_book_tab": "misc",
            "result": {"count": 1, "id": item(f"{t}cannabis_butter")},
        }))
        # Brownies: la olla saca dos con una mantequilla, la mesa de crafteo uno.
        write(recipes / f"{t}cannabis_brownie.json", only_with(FD, {
            "type": f"{FD}:cooking",
            "cookingtime": 200,
            "experience": 0.35,
            "ingredients": [ing(item(f"{t}cannabis_butter")), ing("minecraft:cocoa_beans"), ing("minecraft:sugar"),
                            ing("minecraft:wheat")],
            "recipe_book_tab": "meals",
            "result": {"count": 2, "id": item(f"{t}cannabis_brownie")},
        }))


def create() -> None:
    """Create (en 1.21.1 solo hay version NeoForge; el fluido usa el formato de NeoForge).

    La mezcladora calentada hace la mantequilla como el caldero (hierba seca y
    un cubo de agua, dos mantequillas) y la mezcladora sin calor los brownies.
    Las hojas ya se secan solas con el ventilador sobre lava: usa la receta de horno.
    """
    recipes = DATA / "highcraft" / "recipe" / "compat" / CREATE
    for t in TIERS:
        write(recipes / f"{t}cannabis_butter.json", only_with(CREATE, {
            "type": f"{CREATE}:mixing",
            "heat_requirement": "heated",
            "ingredients": [ing(item(f"{t}dried_marijuana")),
                            {"type": "neoforge:single", "amount": 1000, "fluid": "minecraft:water"}],
            "results": [{"count": 2, "id": item(f"{t}cannabis_butter")}],
        }))
        write(recipes / f"{t}cannabis_brownie.json", only_with(CREATE, {
            "type": f"{CREATE}:mixing",
            "ingredients": [ing(item(f"{t}cannabis_butter")), ing("minecraft:cocoa_beans"), ing("minecraft:sugar"),
                            ing("minecraft:wheat")],
            "results": [{"count": 2, "id": item(f"{t}cannabis_brownie")}],
        }))


def main() -> None:
    tags()
    farmers_delight()
    create()
    print(f"compat data in {DATA}")


if __name__ == "__main__":
    main()
