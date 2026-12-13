"""
Assets de la genetica: plantas macho, lampara en ciclo de crecimiento y sustrato
abonado. Parte de las texturas que ya hay en el repo (las de gen_models.py y
gen_textures.py) y escribe solo dentro de este repo. Determinista.

Uso: python scripts/gen_genetics_assets.py
"""
from __future__ import annotations

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "common" / "src" / "main" / "resources" / "assets" / "highcraft"
BLOCK_TEX = ASSETS / "textures" / "block"
MODELS = ASSETS / "models" / "block"
BLOCKSTATES = ASSETS / "blockstates"
NS = "highcraft"

TIERS = ["normal", "premium", "primo", "legendary"]
FLOWER_AGE = 5

# Sacos de polen: crema con la sombra debajo.
POLLEN = (232, 220, 154, 255)
POLLEN_SHADOW = (168, 150, 82, 255)

# Lampara: los diodos rojos y morados pasan a blancos y azules frios.
GROWTH_SWAP = {
    (0x24, 0x1A, 0x33): (0x18, 0x22, 0x30),  # placa
    (0x8A, 0x3F, 0xE0): (0x4F, 0x86, 0xD9),  # azul
    (0xC9, 0x8B, 0xFF): (0x9C, 0xC8, 0xFF),  # azul claro
    (0xC4, 0x27, 0x5C): (0xB8, 0xD4, 0xF0),  # rojo -> blanco azulado
    (0xFF, 0x5C, 0x8A): (0xE8, 0xF4, 0xFF),  # rojo claro -> blanco
    (0xFF, 0xE8, 0xFA): (0xFF, 0xFF, 0xFF),  # blanco
}

# Sustrato: rampa de cinco marrones, de la sombra al brillo, mas los grumos.
SOIL = [(46, 30, 20), (62, 41, 27), (79, 53, 34), (97, 67, 43), (118, 84, 55)]
COMPOST = (74, 82, 36)
PERLITE = (214, 208, 196)


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    print("  ", path.relative_to(ROOT).as_posix())


def save(im: Image.Image, name: str) -> None:
    im.save(BLOCK_TEX / f"{name}.png")
    print("   textures/block/" + name + ".png")


def male(stage: int) -> Image.Image:
    """La planta de esa etapa, mas palida y con racimos de sacos de polen."""
    im = Image.open(BLOCK_TEX / f"cannabis_crop_stage{stage}.png").convert("RGBA")
    px = im.load()
    w, h = im.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a and g > r and g > b:
                # Un macho tira a verde amarillento: menos resina, menos color.
                px[x, y] = (min(255, r + 18), g, max(0, b - 6), a)
    rnd = random.Random(500 + stage)
    leafy = [(x, y) for y in range(h // 4, h * 3 // 4) for x in range(w)
             if abs(x - w // 2) > 2  # en las ramas, no en el tallo
             and px[x, y][3] and px[x, y][1] > px[x, y][0] and y + 1 < h and px[x, y + 1][3]]
    for x, y in rnd.sample(leafy, min(len(leafy), 6 + stage)):
        px[x, y] = POLLEN
        px[x, y + 1] = POLLEN_SHADOW
    return im


def growth_diodes() -> Image.Image:
    im = Image.open(BLOCK_TEX / "grow_lamp.png").convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if (r, g, b) in GROWTH_SWAP:
                px[x, y] = GROWTH_SWAP[(r, g, b)] + (a,)
    return im


def soil(seed: int, top: bool) -> Image.Image:
    rnd = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            shade = rnd.choice((1, 2, 2, 2, 3, 3))
            if not top and y < 2:
                shade = min(4, shade + 1)      # el borde de arriba, mas claro
            px[x, y] = SOIL[shade] + (255,)
    for _ in range(14 if top else 8):           # grumos: sombra debajo, luz encima
        x, y = rnd.randrange(16), rnd.randrange(15)
        px[x, y] = SOIL[4] + (255,)
        px[x, y + 1] = SOIL[0] + (255,)
    for _ in range(7 if top else 4):
        px[rnd.randrange(16), rnd.randrange(16)] = COMPOST + (255,)
    for _ in range(6 if top else 3):
        px[rnd.randrange(16), rnd.randrange(16)] = PERLITE + (255,)
    return im


def main() -> None:
    print("Texturas:")
    for stage in range(FLOWER_AGE, 8):
        save(male(stage), f"cannabis_crop_stage{stage}_male")
    save(growth_diodes(), "grow_lamp_growth")
    save(soil(71, top=True), "rich_soil_top")
    save(soil(72, top=False), "rich_soil_side")

    print("Modelos:")
    for stage in range(FLOWER_AGE, 8):
        write_json(MODELS / f"cannabis_crop_stage{stage}_male.json", {
            "render_type": "minecraft:cutout",
            "parent": "minecraft:block/cross",
            "textures": {"cross": f"{NS}:block/cannabis_crop_stage{stage}_male"},
        })
    lamp = json.loads((MODELS / "grow_lamp.json").read_text(encoding="utf-8"))
    # grow_lamp.png sigue siendo la de floracion (magenta); el modelo por defecto
    # pasa a la de crecimiento, que es como se coloca sin redstone.
    bloom = dict(lamp, textures=dict(lamp["textures"], diodes=f"{NS}:block/grow_lamp",
                                     particle=f"{NS}:block/grow_lamp"))
    write_json(MODELS / "grow_lamp_bloom.json", bloom)
    lamp["textures"]["diodes"] = f"{NS}:block/grow_lamp_growth"
    lamp["textures"]["particle"] = f"{NS}:block/grow_lamp_growth"
    write_json(MODELS / "grow_lamp.json", lamp)
    write_json(MODELS / "rich_soil.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "top": f"{NS}:block/rich_soil_top",
            "side": f"{NS}:block/rich_soil_side",
            "bottom": f"{NS}:block/rich_soil_side",
        },
    })
    write_json(ASSETS / "items" / "rich_soil.json",
               {"model": {"type": "minecraft:model", "model": f"{NS}:block/rich_soil"}})

    print("Blockstates:")
    female = "female|pollinated"
    parts = [{"when": {"age": str(age)}, "apply": {"model": f"{NS}:block/cannabis_crop_stage{age}"}}
             for age in range(FLOWER_AGE)]
    for age in range(FLOWER_AGE, 7):
        parts.append({"when": {"age": str(age), "sex": female},
                      "apply": {"model": f"{NS}:block/cannabis_crop_stage{age}"}})
        parts.append({"when": {"age": str(age), "sex": "male"},
                      "apply": {"model": f"{NS}:block/cannabis_crop_stage{age}_male"}})
    parts += [{"when": {"age": "7", "sex": female, "quality": str(i)},
               "apply": {"model": f"{NS}:block/cannabis_crop_stage7_{name}"}}
              for i, name in enumerate(TIERS)]
    parts.append({"when": {"age": "7", "sex": "male"},
                  "apply": {"model": f"{NS}:block/cannabis_crop_stage7_male"}})
    write_json(BLOCKSTATES / "cannabis_crop.json", {"multipart": parts})
    write_json(BLOCKSTATES / "grow_lamp.json", {"variants": {
        "bloom=false": {"model": f"{NS}:block/grow_lamp"},
        "bloom=true": {"model": f"{NS}:block/grow_lamp_bloom"},
    }})
    write_json(BLOCKSTATES / "rich_soil.json",
               {"variants": {"": {"model": f"{NS}:block/rich_soil"}}})
    print("Hecho.")


if __name__ == "__main__":
    main()
