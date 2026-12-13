"""Modelos y texturas renovados de los bloques de HighCraft (actualizacion 2.1).

Rehace el bong (cristal con borde, cazoleta de laton, tubo inclinado), la
lampara de cultivo (carcasa colgante con aletas y panel de diodos), el secadero
(cana de bambu de verdad y ramilletes colgando), la mesa de liar (bandeja y
travesanhos) y el sprite del blunt. Los nombres de modelos y texturas son los
mismos de antes, asi que los blockstates y el codigo no cambian.

Las texturas de madera y metal parten de las de vanilla recoloreadas, como
hacen los mods habitualmente; se leen del pack de referencia del estudio si
esta, y si no se dibujan a mano. Escribe solo en este repositorio.

Uso: python scripts/gen_blocks_v2.py
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "common" / "src" / "main" / "resources" / "assets" / "highcraft"
TEX = ASSETS / "textures"
MODELS = ASSETS / "models"

RGB = tuple[int, int, int]


def vanilla(rel: str) -> Image.Image | None:
    """Textura vanilla del pack de referencia del estudio (None fuera del estudio)."""
    studio = ROOT.parents[2]
    if not (studio / "scaffold" / "artstyle.py").is_file():
        return None
    sys.path.insert(0, str(studio))
    try:
        from scaffold import artstyle  # noqa: PLC0415
    except ImportError:
        return None
    img = artstyle.vanilla_texture(rel)
    return None if img is None else img.crop((0, 0, 16, 16))


def recolour(img: Image.Image, base: RGB, top: int = 4) -> Image.Image:
    """Lleva la luminosidad de ``img`` a una rampa de ``base`` (5 tonos, como vanilla)."""
    ramp = shades(base)
    px = [img.getpixel((x, y)) for y in range(img.height) for x in range(img.width)]
    lums = sorted({lum(p) for p in px if p[3] > 0})
    lo, hi = lums[0], lums[-1]
    out = []
    for p in px:
        if p[3] == 0:
            out.append(p)
            continue
        t = 0.0 if hi == lo else (lum(p) - lo) / (hi - lo)
        out.append((*ramp[min(top, int(t * (top + 1)))], p[3]))
    res = Image.new("RGBA", img.size)
    res.putdata(out)
    return res


def lum(p) -> float:
    return 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]


def shades(base: RGB) -> list[RGB]:
    """Cinco tonos de oscuro a claro alrededor de ``base``."""
    def scale(f: float) -> RGB:
        if f <= 1:
            return tuple(max(0, min(255, round(c * f))) for c in base)  # type: ignore[return-value]
        return tuple(max(0, min(255, round(c + (255 - c) * (f - 1)))) for c in base)  # type: ignore[return-value]
    return [scale(0.55), scale(0.75), scale(1.0), scale(1.22), scale(1.45)]


def save(img: Image.Image, rel: str) -> None:
    path = TEX / f"{rel}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def canvas() -> Image.Image:
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


# ── texturas ─────────────────────────────────────────────────────────────────

def glass() -> Image.Image:
    """Cristal verdoso con marco claro (como el vanilla, para que encaje) y un reflejo."""
    img = canvas()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), (150, 214, 188, 64))
    for i in range(16):
        img.putpixel((i, 0), (214, 244, 230, 176))
        img.putpixel((0, i), (214, 244, 230, 176))
        img.putpixel((i, 15), (214, 244, 230, 176))
        img.putpixel((15, i), (214, 244, 230, 176))
    for y in range(3, 12):
        img.putpixel((3, y), (232, 250, 242, 140))
    for y in range(4, 7):
        img.putpixel((4, y), (232, 250, 242, 110))
    img.putpixel((12, 12), (232, 250, 242, 120))
    return img


def metal(base: RGB, rel: str | None = None) -> Image.Image:
    """Placa de metal: vanilla recoloreado si hay pack, si no un bisel sencillo."""
    src = vanilla(rel) if rel else None
    if src is not None:
        return recolour(src, base)
    r = shades(base)
    img = canvas()
    for y in range(16):
        for x in range(16):
            c = r[2]
            if x == 0 or y == 0:
                c = r[3]
            if x == 15 or y == 15:
                c = r[1]
            if (x + y) % 7 == 0 and 2 < x < 13:
                c = r[3]
            img.putpixel((x, y), (*c, 255))
    return img


def fins(base: RGB) -> Image.Image:
    """Disipador: aletas horizontales, cada una con su luz y su sombra."""
    r = shades(base)
    img = canvas()
    for y in range(16):
        row = (r[3], r[2], r[2], r[0])[y % 4]
        for x in range(16):
            c = row
            if x in (0, 15):
                c = r[1]
            img.putpixel((x, y), (*c, 255))
    return img


def diodes(panel: RGB, core: RGB, ring: RGB) -> Image.Image:
    """Panel de diodos: rejilla de 4x4 leds de 2x2 sobre fondo oscuro."""
    p = shades(panel)
    img = canvas()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), (*(p[1] if (x in (0, 15) or y in (0, 15)) else p[2]), 255))
    for gy in range(4):
        for gx in range(4):
            x0, y0 = 1 + gx * 4, 1 + gy * 4
            img.putpixel((x0 + 1, y0 + 1), (*core, 255))
            img.putpixel((x0 + 2, y0 + 1), (*ring, 255))
            img.putpixel((x0 + 1, y0 + 2), (*ring, 255))
            img.putpixel((x0 + 2, y0 + 2), (*p[3], 255))
    return img


def water(alpha: int = 168) -> Image.Image:
    r = shades((64, 140, 150))
    img = canvas()
    for y in range(16):
        for x in range(16):
            c = r[2] if (y + x // 5) % 5 else r[3]
            if y > 11:
                c = r[1]
            img.putpixel((x, y), (*c, alpha))
    return img


def hanging(leaf: Image.Image, base: RGB | None) -> Image.Image:
    """Ramillete colgando: la hoja del item boca abajo, con un hilo arriba."""
    img = leaf.transpose(Image.Transpose.FLIP_TOP_BOTTOM)
    if base is not None:
        img = recolour(img, base)
    for y in range(0, 2):
        img.putpixel((7, y), (120, 96, 60, 255))
        img.putpixel((8, y), (92, 72, 44, 255))
    return img


def blunt() -> Image.Image:
    """Blunt: puro de hoja marron en diagonal, con una vena clara en espiral y punta oscura."""
    r = shades((122, 80, 46))
    img = canvas()
    for i in range(11):
        x, y = 3 + i, 12 - i
        for dx, dy, c in ((0, 0, r[2]), (1, 0, r[2]), (0, -1, r[3]), (1, 1, r[1]), (-1, 0, r[1]),
                          (0, 1, r[0]), (2, 0, r[0]), (1, -1, r[0]), (-1, -1, r[0])):
            px, py = x + dx, y + dy
            if 0 <= px < 16 and 0 <= py < 16 and img.getpixel((px, py))[3] == 0:
                img.putpixel((px, py), (*c, 255))
        if i % 3 == 1:
            img.putpixel((x, y), (*r[4], 255))
    for x, y in ((13, 2), (14, 2), (14, 3)):
        img.putpixel((x, y), (*shades((70, 52, 40))[1], 255))
    return img


# ── modelos ──────────────────────────────────────────────────────────────────

FACES = ("north", "east", "south", "west", "up", "down")


def el(frm, to, tex, faces=FACES, rot=None, shade=True, uv=None) -> dict:
    e = {"from": list(frm), "to": list(to), "shade": shade,
         "faces": {f: {"texture": f"#{tex}", "uv": list(uv or (0, 0, 16, 16))} for f in faces}}
    if rot:
        e["rotation"] = rot
    return e


def model(name: str, textures: dict, elements: list, render: str | None = None,
          ao: bool = True) -> None:
    data: dict = {}
    if render:
        data["render_type"] = render
    data["parent"] = "block/block"
    if not ao:
        data["ambientocclusion"] = False
    data["textures"] = {**textures, "particle": next(iter(textures.values()))}
    data["elements"] = elements
    path = MODELS / "block" / f"{name}.json"
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def bong_models() -> None:
    stem = {"origin": [9, 3, 8], "axis": "z", "angle": 45}
    model("bong", {"glass": "highcraft:block/bong", "bowl": "highcraft:block/bong_bowl"}, [
        el((4, 0, 4), (12, 6, 12), "glass"),                    # camara
        el((5, 6, 5), (11, 7, 11), "glass"),                    # hombro
        el((6.5, 7, 6.5), (9.5, 14, 9.5), "glass"),             # cuello
        el((6, 10, 6), (10, 10.5, 10), "glass"),                # pellizco del hielo
        el((5.75, 14, 5.75), (10.25, 15.5, 10.25), "glass"),    # boquilla
        el((9, 2.5, 7.25), (14.5, 4, 8.75), "glass", rot=stem),  # tubo inclinado
        el((12, 6.5, 6.5), (15, 8.5, 9.5), "bowl", uv=(2, 2, 8, 6)),  # cazoleta
        el((12.75, 5.5, 7.25), (14.25, 6.5, 8.75), "bowl", uv=(4, 4, 6, 6)),
    ], render="minecraft:translucent")
    model("bong_water", {"water": "highcraft:block/bong_water"},
          [el((4.4, 0.4, 4.4), (11.6, 4.0, 11.6), "water")], render="minecraft:translucent")
    model("bong_charge", {"charge": "highcraft:block/bong_charge"},
          [el((12.4, 8.5, 6.9), (14.6, 8.9, 9.1), "charge",
              faces=("up", "north", "south", "east", "west"))],
          render="minecraft:translucent")


def lamp_models() -> None:
    def lamp(name: str, diode_tex: str) -> None:
        elements = [
            el((6, 15.5, 6), (10, 16, 10), "sink"),               # placa de techo
            el((7.25, 12.5, 7.25), (8.75, 15.5, 8.75), "chassis"),  # varilla
            el((3, 12, 3), (13, 12.5, 13), "chassis"),            # tapa
            el((1, 9, 1), (15, 12, 15), "chassis"),               # carcasa
            el((1.5, 8, 1.5), (14.5, 9, 14.5), "chassis"),        # reflector
            el((2, 7.9, 2), (14, 8, 14), "diodes", faces=("down",), shade=False),
        ]
        for x in (3.5, 6, 9, 11.5):                              # aletas
            elements.append(el((x, 12.5, 3.5), (x + 1, 13.5, 12.5), "sink"))
        textures = {"chassis": "highcraft:block/grow_lamp_side",
                    "sink": "highcraft:block/grow_lamp_top", "diodes": diode_tex}
        model(name, textures, elements)
    lamp("grow_lamp", "highcraft:block/grow_lamp_growth")
    lamp("grow_lamp_bloom", "highcraft:block/grow_lamp")


def rack_models() -> None:
    def bundles(tex: str) -> list[dict]:
        out = [el((0.5, 8, 0.5), (15.5, 8.4, 15.5), "content", faces=("up", "down"), shade=False)]
        for cx, cz in ((2.2, 5), (5.8, 10.5), (9.4, 5), (13.0, 10.5)):
            for angle in (45, -45):
                rot = {"origin": [cx, 4, cz], "axis": "y", "angle": angle}
                out.append(el((cx - 2.25, 1.25, cz), (cx + 2.25, 6.75, cz), "bundle",
                              faces=("north", "south"), rot=rot, shade=False))
        return out
    for state in ("wet", "dry"):
        model(f"drying_rack_{state}", {"content": f"highcraft:block/drying_rack_{state}",
                                       "bundle": f"highcraft:block/drying_rack_bundle_{state}"},
              bundles(state), render="minecraft:cutout", ao=False)


def table_model() -> None:
    path = MODELS / "block" / "rolling_table.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    base = data["elements"][:5]  # patas y tablero de antes
    extra = [
        el((3.5, 3, 1.75), (12.5, 4.5, 2.75), "side"),
        el((3.5, 3, 13.25), (12.5, 4.5, 14.25), "side"),
        el((1.75, 3, 3.5), (2.75, 4.5, 12.5), "side"),
        el((13.25, 3, 3.5), (14.25, 4.5, 12.5), "side"),
        el((0, 13, 0), (16, 13.75, 1), "side"), el((0, 13, 15), (16, 13.75, 16), "side"),
        el((0, 13, 1), (1, 13.75, 15), "side"), el((15, 13, 1), (16, 13.75, 15), "side"),
    ]
    data["elements"] = base + extra
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def tan_sprite(rel: str) -> None:
    """El item del secadero con el mismo bambu tostado que el bloque."""
    img = Image.open(TEX / f"{rel}.png").convert("RGBA")
    save(recolour(img, (150, 116, 62), top=2), rel)


def pebbles() -> Image.Image:
    """Bolitas de arcilla expandida: circulos de 3 px en tonos de terracota, en mosaico."""
    r = shades((176, 98, 58))
    img = Image.new("RGBA", (16, 16), (*r[0], 255))
    for cx, cy in ((2, 2), (7, 1), (12, 3), (4, 7), (9, 6), (14, 8), (1, 11), (6, 12), (11, 11),
                   (15, 14), (3, 15), (9, 15)):
        for dx, dy, c in ((0, 0, r[3]), (1, 0, r[2]), (0, 1, r[2]), (-1, 0, r[2]), (0, -1, r[4]),
                          (1, 1, r[1]), (-1, 1, r[1]), (1, -1, r[2]), (-1, -1, r[3])):
            img.putpixel(((cx + dx) % 16, (cy + dy) % 16), (*c, 255))
    return img


def tray_assets() -> None:
    """Bandeja hidroponica: cubeta de piedra con bolitas de arcilla; agua aparte, translucida."""
    stone = vanilla("block/smooth_stone")
    save(recolour(stone, (92, 104, 98)) if stone is not None else metal((92, 104, 98)),
         "block/hydroponic_tray_side")
    save(pebbles(), "block/hydroponic_tray_media")
    save(water(104), "block/hydroponic_tray_water")
    side, media = "highcraft:block/hydroponic_tray_side", "highcraft:block/hydroponic_tray_media"
    model("hydroponic_tray", {"side": side, "media": media}, [
        el((0, 0, 0), (16, 2, 16), "side"),
        el((0, 2, 0), (16, 15, 1.5), "side"), el((0, 2, 14.5), (16, 15, 16), "side"),
        el((0, 2, 1.5), (1.5, 15, 14.5), "side"), el((14.5, 2, 1.5), (16, 15, 14.5), "side"),
        el((1.5, 2, 1.5), (14.5, 14, 14.5), "media", faces=("up",)),
    ])
    model("hydroponic_tray_water", {"water": "highcraft:block/hydroponic_tray_water"},
          [el((1.5, 14, 1.5), (14.5, 14.75, 14.5), "water", faces=("up",))],
          render="minecraft:translucent")
    states = {"multipart": [{"apply": {"model": "highcraft:block/hydroponic_tray"}},
                            {"when": {"filled": "true"},
                             "apply": {"model": "highcraft:block/hydroponic_tray_water"}}]}
    item = {"model": {"type": "minecraft:model", "model": "highcraft:block/hydroponic_tray"}}
    for path, data in ((ASSETS / "blockstates" / "hydroponic_tray.json", states),
                       (ASSETS / "items" / "hydroponic_tray.json", item)):
        path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def tea(liquid: RGB) -> Image.Image:
    """Botella vanilla con el liquido teñido del color del te (botella dibujada si no hay pack)."""
    bottle, overlay = vanilla("item/potion"), vanilla("item/potion_overlay")
    if bottle is None or overlay is None:
        img = canvas()
        ramp = shades(liquid)
        for y in range(6, 15):
            for x in range(4, 12):
                img.putpixel((x, y), (*ramp[2 if x > 5 else 3], 255))
        for x in range(4, 12):
            img.putpixel((x, 15), (*ramp[0], 255))
        for y in range(2, 6):
            for x in range(6, 10):
                img.putpixel((x, y), (200, 214, 222, 255))
        return img
    img = recolour(overlay, liquid)
    img.alpha_composite(bottle)
    return outline(img)


def outline(img: Image.Image, factor: float = 0.55) -> Image.Image:
    """Oscurece los pixeles del borde (los que tocan transparencia), como el contorno vanilla."""
    out = img.copy()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            p = img.getpixel((x, y))
            if p[3] == 0:
                continue
            edge = any(not (0 <= x + dx < w and 0 <= y + dy < h)
                       or img.getpixel((x + dx, y + dy))[3] == 0
                       for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if edge:
                out.putpixel((x, y), (*(round(c * factor) for c in p[:3]), 255))
    return out


def vaporizer_assets() -> None:
    """Vaporizador: base de cobre, camara de cristal y boquilla; cogollo visible si esta cargado."""
    copper = vanilla("block/copper_block")
    save(recolour(copper, (176, 104, 70)) if copper is not None else metal((176, 104, 70)),
         "block/vaporizer_base")
    body, glass_tex = "highcraft:block/vaporizer_base", "highcraft:block/bong"
    model("vaporizer", {"body": body, "glass": glass_tex}, [
        el((4, 0, 4), (12, 4, 12), "body"),
        el((4.5, 4, 4.5), (11.5, 5, 11.5), "body", uv=(1, 1, 15, 3)),
        el((5.5, 5, 5.5), (10.5, 10, 10.5), "glass"),
        el((7, 10, 7), (9, 11, 9), "body", uv=(6, 6, 10, 8)),
        el((12, 2, 7.25), (13.5, 3, 8.75), "body", uv=(4, 4, 6, 6)),
    ], render="minecraft:translucent")
    model("vaporizer_charge", {"charge": "highcraft:block/bong_charge"},
          [el((6.5, 5, 6.5), (9.5, 6.5, 9.5), "charge",
              faces=("up", "north", "south", "east", "west"))],
          render="minecraft:translucent")
    states = {"multipart": [{"apply": {"model": "highcraft:block/vaporizer"}},
                            {"when": {"charge": "1|2|3|4"},
                             "apply": {"model": "highcraft:block/vaporizer_charge"}}]}
    item = {"model": {"type": "minecraft:model", "model": "highcraft:block/vaporizer"}}
    for path, data in ((ASSETS / "blockstates" / "vaporizer.json", states),
                       (ASSETS / "items" / "vaporizer.json", item)):
        path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


TEA_COLOURS: dict[str, RGB] = {"": (124, 140, 58), "premium_": (82, 146, 112),
                               "primo_": (146, 98, 142), "legendary_": (198, 154, 52)}


def tea_items() -> None:
    for prefix, colour in TEA_COLOURS.items():
        name = f"{prefix}cannabis_tea"
        save(tea(colour), f"item/{name}")
        item_model = {"parent": "minecraft:item/generated",
                      "textures": {"layer0": f"highcraft:item/{name}"}}
        item = {"model": {"type": "minecraft:model", "model": f"highcraft:item/{name}"}}
        for path, data in ((MODELS / "item" / f"{name}.json", item_model),
                           (ASSETS / "items" / f"{name}.json", item)):
            path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def main() -> None:
    save(glass(), "block/bong")
    save(metal((176, 132, 62), "block/gold_block"), "block/bong_bowl")
    save(water(), "block/bong_water")
    save(metal((84, 88, 96), "block/iron_block"), "block/grow_lamp_side")
    save(fins((98, 102, 110)), "block/grow_lamp_top")
    save(diodes((92, 70, 104), (252, 206, 246), (214, 132, 210)), "block/grow_lamp")
    save(diodes((70, 84, 106), (232, 244, 255), (156, 192, 236)), "block/grow_lamp_growth")
    bamboo = vanilla("block/bamboo_block")
    if bamboo is not None:
        save(recolour(bamboo, (176, 150, 88)), "block/drying_rack")
    leaf = Image.open(TEX / "item" / "marijuana_leaves.png").convert("RGBA")
    save(hanging(leaf, None), "block/drying_rack_bundle_wet")
    save(hanging(leaf, (128, 118, 62)), "block/drying_rack_bundle_dry")
    save(blunt(), "item/blunt")
    tan_sprite("item/drying_rack")
    bong_models()
    lamp_models()
    rack_models()
    table_model()
    tray_assets()
    vaporizer_assets()
    tea_items()
    print(f"blocks v2 written to {ASSETS}")


if __name__ == "__main__":
    main()
