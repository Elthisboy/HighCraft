"""
Genera las texturas que faltaban del mod (las que eran PNG de 1x1) mas las de los
tiers y bloques nuevos. Determinista: misma salida en cada ejecucion.
"""
import colorsys
import os
import random
from PIL import Image

ROOT = os.path.join(
    r"D:\Cristopher\Documents\minecraft\Nuevas VERSIONES de mod",
    "HighCraft_Mental_Journey", "HighCraft_Multiloader",
    "common", "src", "main", "resources", "assets", "highcraft", "textures")
ITEM = os.path.join(ROOT, "item")
BLOCK = os.path.join(ROOT, "block")

S = 16
T = (0, 0, 0, 0)


# ── utilidades ───────────────────────────────────────────────────────────────

def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def from_ascii(rows, palette):
    im = Image.new("RGBA", (S, S), T)
    px = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != "." and ch in palette:
                px[x, y] = palette[ch]
    return im


def save(im, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path)
    print("  ", os.path.relpath(path, ROOT).replace("\\", "/"))


def shift_hue(im, hue_target, sat_scale=1.0, val_scale=1.0, only=None):
    """Reasigna el tono conservando luminosidad y alfa. `only` filtra por color."""
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if only is not None and not only(r, g, b):
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if s < 0.06:          # gris puro: no se tinta
                continue
            s = min(1.0, s * sat_scale)
            v = min(1.0, v * val_scale)
            r2, g2, b2 = colorsys.hsv_to_rgb(hue_target, s, v)
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    return out


def sparkle(im, color, seed, count=5):
    """Puntos brillantes para el tier legendario."""
    rnd = random.Random(seed)
    out = im.copy()
    px = out.load()
    solid = [(x, y) for y in range(out.height) for x in range(out.width)
             if px[x, y][3] > 0]
    if not solid:
        return out
    for x, y in rnd.sample(solid, min(count, len(solid))):
        px[x, y] = color
    return out


# ── paletas ──────────────────────────────────────────────────────────────────

# tono objetivo (0..1) de cada calidad para el recoloreado
TIER_HUE = {
    "premium": 0.42,     # verde esmeralda, para que no se confunda con el normal
    "primo": 0.78,       # morado "purple haze"
    "legendary": 0.11,   # dorado
}
TIER_SAT = {"premium": 1.30, "primo": 1.00, "legendary": 1.05}
TIER_VAL = {"premium": 1.05, "primo": 0.95, "legendary": 1.12}

GOLD = hexc("FFF0A8")

WOOD_D = hexc("4A331C")
WOOD_M = hexc("6B4A28")
WOOD_L = hexc("8C6537")
BAMBOO_D = hexc("6E7A2C")
BAMBOO_M = hexc("93A33C")
BAMBOO_L = hexc("B7C755")
GLASS_D = hexc("7FB8BC")
GLASS_M = hexc("A9DBDE")
GLASS_L = hexc("D8F4F6")
WATER = hexc("3E8E5A")
WATER_L = hexc("58B076")
HERB_D = hexc("3C581B")
HERB_M = hexc("5C920B")
HERB_L = hexc("83D433")
CHOC_D = hexc("2E1B0E")
CHOC_M = hexc("4B2F18")
CHOC_L = hexc("6A4423")
PAPER = hexc("EFEFEF")
PAPER_D = hexc("CECECE")
EMBER = hexc("FF7A18")
EMBER_L = hexc("FFC24A")
METAL_D = hexc("3A3F45")
METAL_M = hexc("5C646D")
METAL_L = hexc("8A939D")
LAMP = hexc("FFE79A")
LAMP_C = hexc("FFF8DC")

# Panel UV de cultivo. Un panel de verdad no es una bombilla amarilla: es una
# placa oscura con diodos rojo lejano y azul real, que juntos tiran a magenta.
UV_BOARD = hexc("241A33")
UV_BLUE = hexc("8A3FE0")
UV_BLUE_C = hexc("C98BFF")
UV_RED = hexc("C4275C")
UV_RED_C = hexc("FF5C8A")
UV_WHITE = hexc("FFE8FA")


# ── sprites dibujados a mano ─────────────────────────────────────────────────

BROWNIE = [
    "................",
    "................",
    "................",
    "...LLLLLLLLLL...",
    "..LMMMMMMMMMML..",
    "..LMgMMMMgMMML..",
    "..LMMMMMMMMMML..",
    "..LMMMgMMMMMgL..",
    "..LMMMMMMMMMML..",
    "..LMgMMMMgMMML..",
    "..LMMMMMMMMMML..",
    "..LMMMgMMMMMML..",
    "..LDDDDDDDDDDL..",
    "...DDDDDDDDDD...",
    "................",
    "................",
]
BROWNIE_PAL = {"L": CHOC_L, "M": CHOC_M, "D": CHOC_D, "g": HERB_L}

PIPE = [
    "................",
    "..WWWWWW........",
    ".WwwwwwwW.......",
    ".WwhhhhwW.......",
    ".WwhhhhwW.......",
    ".WwwwwwwW.......",
    ".WwwwwwwW.s.....",
    ".WwwwwwwWss.....",
    ".WWwwwwWs.......",
    "..WwwwWs........",
    "..WWWWs.........",
    "....ss..........",
    "...ss...........",
    "..ss............",
    "..s.............",
    "................",
]
PIPE_PAL = {"W": WOOD_D, "w": WOOD_M, "h": HERB_D, "s": WOOD_L}

BONG_ITEM = [
    "......gg........",
    ".....gGg........",
    ".....gGg........",
    "......gGg.......",
    "......gGg.......",
    "......gGg.......",
    "......gGg.......",
    "......gGg.......",
    ".....gGGGg......",
    "....gGGGGGg.....",
    "....gGwwwGg.....",
    "....gGwwwGg.....",
    "....gwwwwwg.....",
    "....gwwwwwg.....",
    ".....ggggg......",
    "................",
]
BONG_PAL = {"g": GLASS_D, "G": GLASS_L, "w": WATER}

RACK_ITEM = [
    "................",
    "................",
    "..BBBBBBBBBBBB..",
    "..B..........B..",
    "..B.l..l..l..B..",
    "..B.l..l..l..B..",
    "..BBBBBBBBBBBB..",
    "..B..........B..",
    "..B.l..l..l..B..",
    "..B.l..l..l..B..",
    "..BBBBBBBBBBBB..",
    "..B..........B..",
    "..B..........B..",
    "..b..........b..",
    "..b..........b..",
    "................",
]
RACK_PAL = {"B": BAMBOO_M, "b": BAMBOO_D, "l": HERB_M}

# Cara emisora del panel, la que mira al cultivo: rejilla de diodos alternando
# rojo y azul sobre placa oscura. La fila de arriba de cada diodo va clara para
# que se lea como una lente y no como un cuadrado plano.
GROW_LAMP = [
    "MMMMMMMMMMMMMMMM",
    "MUbRbwbUbRbwbUbM",
    "MbbbbbbbbbbbbbbM",
    "MRbwbUbRbwbUbRbM",
    "MbbbbbbbbbbbbbbM",
    "MwbUbRbwbUbRbwbM",
    "MbbbbbbbbbbbbbbM",
    "MUbRbwbUbRbwbUbM",
    "MbbbbbbbbbbbbbbM",
    "MRbwbUbRbwbUbRbM",
    "MbbbbbbbbbbbbbbM",
    "MwbUbRbwbUbRbwbM",
    "MbbbbbbbbbbbbbbM",
    "MUbRbwbUbRbwbUbM",
    "MbbbbbbbbbbbbbbM",
    "MMMMMMMMMMMMMMMM",
]
GROW_LAMP_PAL = {
    "M": METAL_D, "d": METAL_L, "a": METAL_M, "b": UV_BOARD,
    "U": UV_BLUE_C, "u": UV_BLUE, "R": UV_RED_C, "r": UV_RED, "w": UV_WHITE,
}

# Tapa: aletas de disipador, que es lo que lleva un panel encima.
GROW_LAMP_TOP = [
    "MMMMMMMMMMMMMMMM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MMMMMMMMMMMMMMMM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MddaaddaaddaaddM",
    "MMMMMMMMMMMMMMMM",
]

# Canto: carcasa metalica con rejillas de ventilacion.
#
# Sin nada de color: las piezas del chasis son bajas y estrechas, asi que Minecraft
# les calcula la UV segun su tamanho y cada una acaba ensenhando una franja distinta
# de esta textura. Una linea morada aqui abajo salia por sitios donde no tocaba.
# Simetrica arriba y abajo por lo mismo.
GROW_LAMP_SIDE = [
    "MMMMMMMMMMMMMMMM",
    "MddddddddddddddM",
    "MaaaaaaaaaaaaaaM",
    "MaaaaaaaaaaaaaaM",
    "MaMMMMMMMMMMMMaM",
    "MaaaaaaaaaaaaaaM",
    "MaaaaaaaaaaaaaaM",
    "MaMMMMMMMMMMMMaM",
    "MaaaaaaaaaaaaaaM",
    "MaaaaaaaaaaaaaaM",
    "MaMMMMMMMMMMMMaM",
    "MaaaaaaaaaaaaaaM",
    "MaaaaaaaaaaaaaaM",
    "MaaaaaaaaaaaaaaM",
    "MddddddddddddddM",
    "MMMMMMMMMMMMMMMM",
]

# textura de las caras del modelo del secadero: canas de bambu verticales
RACK_BLOCK = [
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".LLL.LLL.LLL.LL.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".LLL.LLL.LLL.LL.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
    ".LLL.LLL.LLL.LL.",
    ".BbB.BbB.BbB.Bb.",
    ".BbB.BbB.BbB.Bb.",
]
RACK_BLOCK_PAL = {"B": BAMBOO_D, "b": BAMBOO_M, "L": BAMBOO_L}

# contenido del secadero: hojas frescas (se ve desde arriba)
RACK_CONTENT_WET = [
    "................",
    ".ll..l..ll...l..",
    ".lLl.ll.lLl.ll..",
    "..l..lLl.l..lL..",
    "................",
    "..l..ll..l..ll..",
    ".lLl.lLl.lL.lL..",
    "..l...l..ll..l..",
    "................",
    ".ll..l..ll..l...",
    ".lLl.lL.lLl.lL..",
    "..l..ll..l..ll..",
    "................",
    "..l..ll..l..l...",
    ".lLl.lL.lLl.lL..",
    "................",
]
RACK_WET_PAL = {"l": HERB_D, "L": HERB_L}

BONG_BLOCK = [
    "....gGGGGGGg....",
    "...gGhhhhhhGg...",
    "...gGhhhhhhGg...",
    "...gGGGGGGGGg...",
    "...gG......Gg...",
    "...gG......Gg...",
    "...gG......Gg...",
    "...gG......Gg...",
    "..gGG......GGg..",
    "..gG........Gg..",
    "..gG........Gg..",
    "..gG........Gg..",
    "..gG........Gg..",
    "..gGG......GGg..",
    "...gGGGGGGGGg...",
    "....gggggggg....",
]
BONG_BLOCK_PAL = {"g": GLASS_D, "G": GLASS_M, "h": GLASS_L}

BONG_WATER = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "....wWWWWWWw....",
    "....wwwwwwww....",
    "....wwwwwwww....",
    "....wwwwwwww....",
    "....wwwwwwww....",
    "....wwwwwwww....",
    ".....wwwwww.....",
    "................",
]
BONG_WATER_PAL = {"w": WATER, "W": WATER_L}

BONG_CHARGE = [
    "....hHHHHHHh....",
    "....hHhHhHHh....",
    ".....hHHHHh.....",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
]
BONG_CHARGE_PAL = {"h": HERB_D, "H": HERB_M}


FILTER_TIP = [
    "................",
    "................",
    "................",
    "....pppppp......",
    "...pccccccp.....",
    "..pccwwwwccp....",
    "..pcwwwwwwcp....",
    "..pcwwwwwwcp....",
    "..pccwwwwccp....",
    "...pccccccp.....",
    "....pppppp......",
    "................",
    "................",
    "................",
    "................",
    "................",
]
FILTER_PAL = {"p": hexc("8A6E20"), "c": hexc("E3C580"), "w": hexc("FFF0D6")}

BUTTER = [
    "................",
    "................",
    "................",
    "....BBBBBBB.....",
    "...BbbbbbbbB....",
    "...BbLLLLLbB....",
    "...BbLLLLLbB....",
    "...BbLLLLLbB....",
    "...BbbbbbbbB....",
    "...BBBBBBBBB....",
    "....DDDDDDD.....",
    "................",
    "................",
    "................",
    "................",
    "................",
]
BUTTER_PAL = {"B": hexc("C9A227"), "b": hexc("E8C64A"), "L": hexc("F7E285"), "D": hexc("9A7A18")}

COOKIE = [
    "................",
    "................",
    ".....CCCCC......",
    "...CCcccccCC....",
    "..CcccgcccgcC...",
    "..CccccccccC....",
    "..CcgccccgccC...",
    "..CccccccccC....",
    "..CccgcccccC....",
    "...CCcccccCC....",
    ".....CCCCC......",
    "................",
    "................",
    "................",
    "................",
    "................",
]
COOKIE_PAL = {"C": hexc("8A5A2B"), "c": hexc("B5813F"), "g": hexc("5C920B")}


def blunt_from_joint(joint):
    """El blunt es el porro pero liado en hoja de bambu en vez de papel."""
    out = joint.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            lum = (r + g + b) / 3
            if lum > 190:                      # papel blanco -> bambu claro
                px[x, y] = BAMBOO_L
            elif lum > 150:
                px[x, y] = BAMBOO_M
            elif lum > 100:
                px[x, y] = BAMBOO_D
    return out


def villager_texture():
    """Sobrecapa de profesion del aldeano traficante (64x64, delantal verde)."""
    import random as _random
    rnd = _random.Random(7)
    im = Image.new("RGBA", (64, 64), T)

    def patch(box, base, jitter=10):
        x0, y0, x1, y1 = box
        for y in range(y0, y1):
            for x in range(x0, x1):
                j = rnd.choice([-jitter, 0, jitter])
                im.putpixel((x, y), (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255))

    green = (74, 120, 44)
    dark = (52, 86, 30)
    patch((16, 20, 44, 38), green)   # torso
    patch((0, 38, 28, 64), green)    # tunica
    patch((8, 42, 16, 60), dark, 6)  # delantal
    for (x, y) in [(11, 46), (12, 45), (12, 46), (12, 47), (13, 46), (12, 48), (12, 49)]:
        im.putpixel((x, y), (140, 200, 80, 255))

    path = os.path.join(ROOT, "entity", "villager", "profession", "cannabis_trader.png")
    save(im, path)


def effect_icon():
    """
    Icono del efecto `high` (18x18), que es el tamanho que espera el atlas de
    efectos. Sin el, en la lista de efectos sale la textura rosa y negra.
    Se reaprovecha la hoja del item, centrada y con un brillo detras.
    """
    leaves = Image.open(os.path.join(ITEM, "marijuana_leaves.png")).convert("RGBA")
    icon = Image.new("RGBA", (18, 18), T)

    # Halo verde suave para que destaque sobre el fondo oscuro del HUD.
    halo = Image.new("RGBA", (18, 18), T)
    hp = halo.load()
    for y in range(18):
        for x in range(18):
            d = ((x - 8.5) ** 2 + (y - 8.5) ** 2) ** 0.5
            if d < 8.0:
                alpha = int(70 * (1.0 - d / 8.0))
                hp[x, y] = (124, 200, 80, alpha)
    icon.alpha_composite(halo)
    icon.alpha_composite(leaves, (1, 1))

    path = os.path.join(ROOT, "mob_effect", "high.png")
    save(icon, path)


def main():
    print("Generando texturas...")

    # ── items dibujados de cero ──────────────────────────────────────────────
    brownie = from_ascii(BROWNIE, BROWNIE_PAL)
    save(brownie, os.path.join(ITEM, "cannabis_brownie.png"))
    empty_pal = dict(PIPE_PAL, h=PIPE_PAL["w"])          # cazoleta vacia
    save(from_ascii(PIPE, empty_pal), os.path.join(ITEM, "wood_pipe.png"))
    loaded = from_ascii(PIPE, PIPE_PAL)                   # con hierba dentro
    save(loaded, os.path.join(ITEM, "wood_pipe_loaded_normal.png"))
    for tier, hue in TIER_HUE.items():
        save(shift_hue(loaded, hue, TIER_SAT[tier], TIER_VAL[tier],
                       only=lambda r, g, b: g > r and g > b),
             os.path.join(ITEM, f"wood_pipe_loaded_{tier}.png"))
    save(from_ascii(BONG_ITEM, BONG_PAL), os.path.join(ITEM, "bong.png"))
    save(from_ascii(RACK_ITEM, RACK_PAL), os.path.join(ITEM, "drying_rack.png"))
    save(from_ascii(FILTER_TIP, FILTER_PAL), os.path.join(ITEM, "filter_tip.png"))

    # ── bloques ──────────────────────────────────────────────────────────────
    # Las baldosas del bong y del secadero las genera gen_models.py, que es quien
    # sabe sobre que geometria se aplican.
    # Tres caras distintas: los diodos miran al cultivo, no a los cuatro vientos.
    save(from_ascii(GROW_LAMP, GROW_LAMP_PAL), os.path.join(BLOCK, "grow_lamp.png"))
    save(from_ascii(GROW_LAMP_TOP, GROW_LAMP_PAL), os.path.join(BLOCK, "grow_lamp_top.png"))
    save(from_ascii(GROW_LAMP_SIDE, GROW_LAMP_PAL), os.path.join(BLOCK, "grow_lamp_side.png"))

    # ── fase 4 del cultivo: faltaba (mezcla de la 3 y la 5) ──────────────────
    st3 = Image.open(os.path.join(BLOCK, "cannabis_crop_stage3.png")).convert("RGBA")
    st5 = Image.open(os.path.join(BLOCK, "cannabis_crop_stage5.png")).convert("RGBA")
    save(Image.blend(st3, st5, 0.5), os.path.join(BLOCK, "cannabis_crop_stage4.png"))

    # ── variantes por calidad ────────────────────────────────────────────────
    leaves = Image.open(os.path.join(ITEM, "marijuana_leaves.png")).convert("RGBA")
    dried = Image.open(os.path.join(ITEM, "dried_marijuana.png")).convert("RGBA")
    joint = Image.open(os.path.join(ITEM, "weed_joint.png")).convert("RGBA")
    joint_use = Image.open(os.path.join(ITEM, "weed_joint_in_use.png")).convert("RGBA")

    save(blunt_from_joint(joint), os.path.join(ITEM, "blunt.png"))
    butter = from_ascii(BUTTER, BUTTER_PAL)
    cookie = from_ascii(COOKIE, COOKIE_PAL)
    save(butter, os.path.join(ITEM, "cannabis_butter.png"))
    save(cookie, os.path.join(ITEM, "cannabis_cookie.png"))

    # En el porro solo se tinta la hierba: ni el papel (gris) ni la brasa
    # encendida (naranja), que tiene que seguir siendo naranja en toda calidad.
    def herb_only(r, g, b):
        grey = abs(r - g) < 12 and abs(g - b) < 12
        ember = r > 180 and r > b + 60 and g < r
        return not grey and not ember

    for tier, hue in TIER_HUE.items():
        sat, val = TIER_SAT[tier], TIER_VAL[tier]
        seed = sum(ord(c) for c in tier)

        lv = shift_hue(leaves, hue, sat, val)
        dr = shift_hue(dried, hue, sat, val)
        jt = shift_hue(joint, hue, sat, val, only=herb_only)
        br = shift_hue(brownie, hue, sat, val, only=lambda r, g, b: g > r and g > b)

        if tier == "legendary":
            lv = sparkle(lv, GOLD, seed, 4)
            dr = sparkle(dr, GOLD, seed + 1, 3)
            br = sparkle(br, GOLD, seed + 2, 3)

        save(lv, os.path.join(ITEM, f"{tier}_marijuana_leaves.png"))
        save(dr, os.path.join(ITEM, f"{tier}_dried_marijuana.png"))
        save(jt, os.path.join(ITEM, f"{tier}_joint.png"))
        save(br, os.path.join(ITEM, f"{tier}_cannabis_brownie.png"))
        save(shift_hue(joint_use, hue, sat, val, only=herb_only),
             os.path.join(ITEM, f"{tier}_joint_in_use.png"))
        save(shift_hue(butter, hue, sat * 0.6, val, only=lambda r, g, b: True),
             os.path.join(ITEM, f"{tier}_cannabis_butter.png"))
        save(shift_hue(cookie, hue, sat, val, only=lambda r, g, b: g > r and g > b),
             os.path.join(ITEM, f"{tier}_cannabis_cookie.png"))

    villager_texture()
    effect_icon()

    print("Hecho.")


if __name__ == "__main__":
    main()
