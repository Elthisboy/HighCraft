"""
Texturas de las ventanas del mod, con el aspecto de los contenedores de vanilla
(panel gris biselado y huecos hundidos). Escribe solo dentro de este repo.

Las posiciones tienen que cuadrar con DryingRackMenu y DryingRackScreen.

Uso: python scripts/gen_gui.py
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
GUI = ROOT / "common" / "src" / "main" / "resources" / "assets" / "highcraft" / "textures" / "gui"

PANEL = (198, 198, 198, 255)
LIGHT = (255, 255, 255, 255)
SHADOW = (85, 85, 85, 255)
OUTLINE = (0, 0, 0, 255)
SLOT_IN = (139, 139, 139, 255)
SLOT_DARK = (55, 55, 55, 255)

WIDTH, HEIGHT = 176, 166

# DryingRackMenu
FIRST_COLUMN, COLUMN_STEP, INPUT_Y, OUTPUT_Y, RACKS = 44, 24, 18, 54, 4
ARROW_W, ARROW_H = 8, 16
ICON_X, ICON_Y = 150, 36

# Flecha hacia abajo: tallo de 4 y punta de 8.
ARROW = [
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "..####..",
    "########",
    ".######.",
    "..####..",
    "..####..",
    "...##...",
    "........",
]

SUN = [
    "................",
    ".......y........",
    "..y....y....y...",
    "...y...y...y....",
    "....y.....y.....",
    "......ooo.......",
    ".....oYYYo......",
    "yyy.oYYYYYo.yyy.",
    ".....oYYYYo.....",
    "......oYYo......",
    "....y..oo..y....",
    "...y...y....y...",
    "..y....y.....y..",
    ".......y........",
    "................",
    "................",
]

CLOUD = [
    "................",
    "................",
    "................",
    "......wwww......",
    ".....wWWWWw.....",
    "..www.WWWWWw....",
    ".wWWWwWWWWWWww..",
    "wWWWWWWWWWWWWWw.",
    "wWWWWWWWWWWWWWw.",
    ".wgggggggggggw..",
    "..wwwwwwwwwww...",
    "................",
    "................",
    "................",
    "................",
    "................",
]

ICON_PAL = {
    "y": (255, 216, 64, 255), "o": (232, 140, 24, 255), "Y": (255, 236, 120, 255),
    "w": (110, 118, 130, 255), "W": (226, 230, 236, 255), "g": (170, 176, 186, 255),
}


def bevel_panel(draw: ImageDraw.ImageDraw) -> None:
    draw.rectangle([0, 0, WIDTH - 1, HEIGHT - 1], fill=PANEL)
    # Contorno negro con esquinas recortadas, como los contenedores de vanilla.
    draw.line([2, 0, WIDTH - 4, 0], fill=OUTLINE)
    draw.line([2, HEIGHT - 1, WIDTH - 3, HEIGHT - 1], fill=OUTLINE)
    draw.line([0, 2, 0, HEIGHT - 4], fill=OUTLINE)
    draw.line([WIDTH - 1, 3, WIDTH - 1, HEIGHT - 3], fill=OUTLINE)
    for x, y in ((1, 1), (WIDTH - 3, 1), (WIDTH - 2, 2), (1, HEIGHT - 3), (2, HEIGHT - 2),
                 (WIDTH - 2, HEIGHT - 2)):
        draw.point((x, y), fill=OUTLINE)
    for x, y in ((0, 0), (1, 0), (0, 1), (WIDTH - 1, 0), (WIDTH - 2, 0),
                 (WIDTH - 1, 1), (WIDTH - 1, 2),
                 (0, HEIGHT - 1), (1, HEIGHT - 1), (0, HEIGHT - 2), (0, HEIGHT - 3),
                 (WIDTH - 1, HEIGHT - 1), (WIDTH - 2, HEIGHT - 1), (WIDTH - 1, HEIGHT - 2)):
        draw.point((x, y), fill=(0, 0, 0, 0))
    draw.rectangle([1, 1, WIDTH - 5, 2], fill=LIGHT)
    draw.rectangle([1, 1, 2, HEIGHT - 5], fill=LIGHT)
    draw.rectangle([4, HEIGHT - 3, WIDTH - 2, HEIGHT - 2], fill=SHADOW)
    draw.rectangle([WIDTH - 3, 4, WIDTH - 2, HEIGHT - 2], fill=SHADOW)


def slot(draw: ImageDraw.ImageDraw, x: int, y: int) -> None:
    """Hueco de 18 x 18 cuyo item va en (x, y)."""
    draw.rectangle([x - 1, y - 1, x + 16, y + 16], fill=SLOT_IN)
    draw.line([x - 1, y - 1, x + 15, y - 1], fill=SLOT_DARK)
    draw.line([x - 1, y - 1, x - 1, y + 15], fill=SLOT_DARK)
    draw.line([x, y + 16, x + 16, y + 16], fill=LIGHT)
    draw.line([x + 16, y, x + 16, y + 16], fill=LIGHT)


def paint(im: Image.Image, rows: list[str], pal: dict, ox: int, oy: int) -> None:
    px = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                px[ox + x, oy + y] = pal[ch]


def arrow_fill(y: int) -> tuple[int, int, int, int]:
    """De verde hoja arriba a dorado seco abajo."""
    t = y / (ARROW_H - 1)
    top, bottom = (92, 170, 40), (214, 170, 72)
    return tuple(round(a + (b - a) * t) for a, b in zip(top, bottom, strict=True)) + (255,)


def drying_rack() -> Image.Image:
    im = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    draw = ImageDraw.Draw(im)
    bevel_panel(draw)
    for rack in range(RACKS):
        x = FIRST_COLUMN + rack * COLUMN_STEP
        slot(draw, x, INPUT_Y)
        slot(draw, x, OUTPUT_Y)
        paint(im, ARROW, {"#": SLOT_IN}, x + 4, INPUT_Y + 17)
    for row in range(3):
        for col in range(9):
            slot(draw, 8 + col * 18, 84 + row * 18)
    for col in range(9):
        slot(draw, 8 + col * 18, 142)
    # Piezas sueltas a la derecha: flecha llena e iconos.
    px = im.load()
    for y, row in enumerate(ARROW):
        for x, ch in enumerate(row):
            if ch == "#":
                px[176 + x, y] = arrow_fill(y)
    paint(im, SUN, ICON_PAL, 176, 16)
    paint(im, CLOUD, ICON_PAL, 192, 16)
    return im


def main() -> None:
    GUI.mkdir(parents=True, exist_ok=True)
    out = GUI / "drying_rack.png"
    drying_rack().save(out)
    print("  ", out.relative_to(ROOT).as_posix())


if __name__ == "__main__":
    main()
