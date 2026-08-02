"""
Texturas de bloque en formato "tile" (para caras de modelos 3D) y todos los
blockstates y modelos de bloque del mod. Determinista.
"""
import json
import os
import random
from PIL import Image

BASE = os.path.join(
    r"D:\Cristopher\Documents\minecraft\Nuevas VERSIONES de mod",
    "HighCraft_Mental_Journey", "HighCraft_Multiloader",
    "common", "src", "main", "resources", "assets", "highcraft")
BLOCK_TEX = os.path.join(BASE, "textures", "block")
BLOCKSTATES = os.path.join(BASE, "blockstates")
BLOCK_MODELS = os.path.join(BASE, "models", "block")
ITEM_MODELS = os.path.join(BASE, "models", "item")

NS = "highcraft"
FACES = ["north", "east", "south", "west", "up", "down"]

# Numero de calidades (CannabisTier). Tiene que cuadrar con el enum de Java.
TIER_COUNT = 4

# Nombre y tono de cada calidad. El tono coincide con TIER_HUE de gen_textures.py
# para que la hierba de la mesa se vea del mismo color que el item.
TIERS = [("normal", None), ("premium", 0.42), ("primo", 0.78), ("legendary", 0.11)]


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)
        f.write("\n")
    print("  ", os.path.relpath(path, BASE).replace("\\", "/"))


# ── texturas tipo baldosa (opacas, para caras de cubos) ──────────────────────

def tile(fn, name, seed):
    rnd = random.Random(seed)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = im.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = fn(x, y, rnd)
    save_png(im, name)


def save_png(im, name):
    path = os.path.join(BLOCK_TEX, name + ".png")
    os.makedirs(BLOCK_TEX, exist_ok=True)
    im.save(path)
    print("   textures/block/" + name + ".png")


def glass(x, y, rnd):
    """
    Cristal SEMITRANSPARENTE. Es lo que hace que se vea el agua de dentro: con el
    cristal opaco los tres bongs se veian identicos.
    """
    edge = x in (0, 15) or y in (0, 15)
    if edge:
        return (150, 200, 204, 210)
    if 0 <= (x - y) % 16 <= 1:          # brillo diagonal
        return (228, 250, 252, 190)
    shade = rnd.choice([0, 6, 12])
    return (170 + shade, 215 + shade // 2, 218 + shade // 2, 110)


def water(x, y, rnd):
    wave = int(6 * ((x + y * 2) % 5 == 0))
    shade = rnd.choice([0, 4, 8])
    return (46 + wave + shade, 128 + wave + shade, 82 + wave + shade, 235)


def bud(x, y, rnd):
    dark = (x * 7 + y * 3) % 5 == 0
    base = (60, 118, 20) if dark else (92, 146, 11)
    jitter = rnd.choice([-8, 0, 8])
    return (max(0, base[0] + jitter), max(0, base[1] + jitter), max(0, base[2] + jitter), 255)


def recolor(im, hue, sat_scale=1.15, val_scale=1.0):
    """Reasigna el tono conservando luminosidad, igual que en gen_textures.py."""
    import colorsys
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, sa, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if sa < 0.06:
                continue
            r2, g2, b2 = colorsys.hsv_to_rgb(hue, min(1.0, sa * sat_scale), min(1.0, v * val_scale))
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    return out


def bamboo(x, y, rnd):
    """
    Canha de bambu opaca. Antes esta textura tenia huecos transparentes y, puesta
    sobre una losa maciza, el secadero parecia una rejilla plana. Ahora los huecos
    del secadero los pone la geometria y la textura es solida.
    """
    if x <= 1 or x >= 14:
        base = (140, 154, 72)           # borde, solo un poco mas oscuro
    elif x in (4, 5):
        base = (214, 228, 132)          # brillo
    else:
        base = (183, 199, 96)
    if y % 6 == 0:                      # nudos de la canha
        base = (158, 172, 78)
    j = rnd.choice([-6, 0, 6])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


def leaf_layer(colors, seed):
    """Capa de hojas sueltas sobre fondo transparente, para poner encima del rack."""
    rnd = random.Random(seed)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    dark, mid, light = colors
    # Hojas de 3x3 en forma de cruz, repartidas sin solaparse mucho.
    spots = [(2, 2), (8, 1), (12, 4), (4, 7), (10, 8), (1, 11), (7, 12), (13, 11)]
    for (cx, cy) in spots:
        for (dx, dy, c) in ((0, 0, light), (-1, 0, mid), (1, 0, mid),
                            (0, -1, mid), (0, 1, mid), (-1, -1, dark), (1, 1, dark)):
            x, y = cx + dx, cy + dy
            if 0 <= x < 16 and 0 <= y < 16:
                px[x, y] = c
    # Unas cuantas motas sueltas.
    for _ in range(10):
        px[rnd.randrange(16), rnd.randrange(16)] = mid
    return im


def barrel_wood(x, y, rnd):
    """Duelas de barril: vetas verticales con dos aros metalicos."""
    if y in (2, 3, 12, 13):
        base = (92, 92, 98)              # aro
    elif x % 5 == 0:
        base = (86, 58, 32)              # junta entre duelas
    else:
        base = (124, 86, 48)
    j = rnd.choice([-8, 0, 8])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


def barrel_top(x, y, rnd):
    """Tapa del barril, con anillos concentricos."""
    d = max(abs(x - 7.5), abs(y - 7.5))
    if d > 7:
        base = (92, 92, 98)
    elif int(d) % 3 == 0:
        base = (96, 66, 36)
    else:
        base = (128, 90, 50)
    j = rnd.choice([-6, 0, 6])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


def table_top(x, y, rnd):
    """Tablero de la mesa de liar: madera clara con una banda de fieltro verde."""
    if 3 <= y <= 12 and 2 <= x <= 13:
        base = (58, 96, 44)              # fieltro
    elif x % 4 == 0:
        base = (140, 104, 58)
    else:
        base = (170, 130, 76)
    j = rnd.choice([-6, 0, 6])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


def table_side(x, y, rnd):
    base = (140, 104, 58) if y < 3 else (170, 130, 76)
    if x % 6 == 0:
        base = (120, 88, 48)
    j = rnd.choice([-6, 0, 6])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


def paper_stack(x, y, rnd):
    """Taco de hojas de papel visto desde arriba. Ocupa toda la textura."""
    edge = x == 0 or x == 15 or y == 0 or y == 15
    if edge:
        base = (188, 188, 190)
    elif (x + y) % 9 == 0:               # cantos de las hojas sueltas
        base = (214, 214, 216)
    else:
        base = (241, 241, 238)
    j = rnd.choice([-4, 0, 4])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


def herb_pile(x, y, rnd):
    """Marihuana seca picada. Ocupa toda la textura, sin bordes transparentes."""
    dark = (x * 5 + y * 3) % 4 == 0
    base = (92, 123, 41) if dark else (124, 150, 60)
    if (x * 3 + y * 7) % 11 == 0:
        base = (156, 182, 84)            # trozos mas claros
    j = rnd.choice([-10, 0, 10])
    return (max(0, base[0] + j), max(0, base[1] + j), max(0, base[2] + j), 255)


# ── ayudas para construir modelos ────────────────────────────────────────────

def cuboid(frm, to, texture, faces=None, shade=True, uv=None):
    """
    Un elemento del modelo.

    Sin `uv`, Minecraft calcula las coordenadas a partir del tamanho del
    elemento, que es lo correcto para piezas estrechas: un liston de 1,6 px de
    ancho ensenha una tira de 1,6 px de la textura. Forzando uv [0,0,16,16] cada
    cara muestra la textura ENTERA comprimida, bordes oscuros incluidos, y una
    celosia acaba pareciendo un borron oscuro.
    """
    used = faces or FACES
    face = {}
    for f in used:
        face[f] = {"texture": texture} if uv is None else {"texture": texture, "uv": uv}
    return {"from": frm, "to": to, "shade": shade, "faces": face}


def model(textures, elements, parent="block/block", ambient_occlusion=True):
    data = {"parent": parent}
    if not ambient_occlusion:
        data["ambientocclusion"] = False
    data["textures"] = textures
    data["elements"] = elements
    return data


def joint_item_models():
    """
    Modelos de los porros. Son los unicos modelos de item que no genera el
    datagen, porque llevan un override para cambiar de textura al fumar.
    """
    for joint in ("weed_joint", "premium_joint", "primo_joint", "legendary_joint"):
        write_json(os.path.join(ITEM_MODELS, joint + ".json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{NS}:item/{joint}"},
            "overrides": [
                {"predicate": {f"{NS}:in_use": 1}, "model": f"{NS}:item/{joint}_in_use"}
            ],
        })
        write_json(os.path.join(ITEM_MODELS, joint + "_in_use.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{NS}:item/{joint}_in_use"},
        })

    # La pipa cambia de modelo segun la calidad cargada.
    write_json(os.path.join(ITEM_MODELS, "wood_pipe.json"), {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"{NS}:item/wood_pipe"},
        "overrides": [
            {"predicate": {f"{NS}:pipe_load": index + 1},
             "model": f"{NS}:item/wood_pipe_loaded_{name}"}
            for index, (name, _) in enumerate(TIERS)
        ],
    })
    for name, _ in TIERS:
        write_json(os.path.join(ITEM_MODELS, f"wood_pipe_loaded_{name}.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{NS}:item/wood_pipe_loaded_{name}"},
        })

    # El barril y la mesa son formas 3D: en el inventario se ensenha el modelo
    # del bloque en vez de inventarles una textura plana.
    for block in ("curing_barrel", "rolling_table"):
        write_json(os.path.join(ITEM_MODELS, block + ".json"),
                   {"parent": f"{NS}:block/{block}"})


def main():
    print("Texturas de bloque:")
    tile(glass, "bong", 11)
    tile(water, "bong_water", 22)
    tile(bud, "bong_charge", 33)
    tile(bamboo, "drying_rack", 44)
    tile(barrel_wood, "curing_barrel", 77)
    tile(barrel_top, "curing_barrel_top", 78)
    tile(table_top, "rolling_table_top", 88)
    tile(table_side, "rolling_table_side", 89)
    tile(paper_stack, "rolling_table_paper", 90)
    tile(herb_pile, "rolling_table_herb", 91)
    base_herb = Image.open(os.path.join(BLOCK_TEX, "rolling_table_herb.png")).convert("RGBA")
    for name, hue in TIERS:
        if hue is None:
            continue
        save_png(recolor(base_herb, hue), f"rolling_table_herb_{name}")
    save_png(leaf_layer(((58, 92, 26), (92, 146, 11), (131, 212, 51)), 55), "drying_rack_wet")
    save_png(leaf_layer(((90, 68, 24), (150, 118, 40), (196, 164, 78), ), 66), "drying_rack_dry")

    print("Modelos de bloque:")

    # ── Secadero ─────────────────────────────────────────────────────────────
    # Cuatro patas, dos vigas y cuatro listones separados. Los huecos por los que
    # se ve son de geometria, no de textura: antes era una losa maciza de 16x16
    # con una textura agujereada y parecia una rejilla plana.
    rack_tex = {"bamboo": f"{NS}:block/drying_rack", "particle": f"{NS}:block/drying_rack"}
    legs = [
        cuboid([1.5, 0, 1.5], [3.5, 6, 3.5], "#bamboo"),
        cuboid([12.5, 0, 1.5], [14.5, 6, 3.5], "#bamboo"),
        cuboid([1.5, 0, 12.5], [3.5, 6, 14.5], "#bamboo"),
        cuboid([12.5, 0, 12.5], [14.5, 6, 14.5], "#bamboo"),
    ]
    beams = [
        cuboid([0, 6, 1.5], [16, 8, 3.5], "#bamboo"),
        cuboid([0, 6, 12.5], [16, 8, 14.5], "#bamboo"),
    ]
    slats = [
        cuboid([x, 6.5, 0], [x + 1.6, 7.5, 16], "#bamboo")
        for x in (1.4, 5.0, 8.6, 12.2)
    ]
    # Sin ambient occlusion: en una celosia de piezas finas, el AO de vanilla
    # mete manchas oscuras en cada cruce y ensucia todo el bloque.
    write_json(os.path.join(BLOCK_MODELS, "drying_rack.json"),
               model(rack_tex, legs + beams + slats, ambient_occlusion=False))

    # Contenido: hojas tumbadas sobre los listones.
    for name in ("drying_rack_wet", "drying_rack_dry"):
        write_json(os.path.join(BLOCK_MODELS, name + ".json"), model(
            {"content": f"{NS}:block/{name}", "particle": f"{NS}:block/{name}"},
            [cuboid([0.5, 8, 0.5], [15.5, 8.4, 15.5], "#content",
                    faces=["up", "down"], shade=False, uv=[0, 0, 16, 16])],
            ambient_occlusion=False))

    # ── Bong ─────────────────────────────────────────────────────────────────
    # Bulbo, cuello, boquilla y un tubo lateral con su cazoleta. El cristal es
    # semitransparente, asi que el agua de dentro se ve; la carga va ENCIMA de la
    # cazoleta, por fuera, para que se vea siempre.
    # El bong si usa la textura completa en cada cara: asi cada tramo de cristal
    # se lee como un panel entero, con su brillo, en vez de una tira.
    full = [0, 0, 16, 16]
    bong_tex = {"glass": f"{NS}:block/bong", "particle": f"{NS}:block/bong"}
    write_json(os.path.join(BLOCK_MODELS, "bong.json"), model(bong_tex, [
        cuboid([4, 0, 4], [12, 6, 12], "#glass", uv=full),            # bulbo
        cuboid([5, 6, 5], [11, 7, 11], "#glass", uv=full),            # hombro
        cuboid([6.5, 7, 6.5], [9.5, 13, 9.5], "#glass", uv=full),     # cuello
        cuboid([5.5, 13, 5.5], [10.5, 15.5, 10.5], "#glass", uv=full),  # boquilla
        cuboid([11.5, 3.5, 7], [14, 5.5, 9], "#glass", uv=full),      # tubo lateral
        cuboid([13, 5.5, 6.5], [15.5, 7.5, 9.5], "#glass", uv=full),  # cazoleta
    ]))
    write_json(os.path.join(BLOCK_MODELS, "bong_water.json"), model(
        {"water": f"{NS}:block/bong_water", "particle": f"{NS}:block/bong_water"},
        [cuboid([4.4, 0.4, 4.4], [11.6, 4.0, 11.6], "#water", uv=full)]))
    write_json(os.path.join(BLOCK_MODELS, "bong_charge.json"), model(
        {"charge": f"{NS}:block/bong_charge", "particle": f"{NS}:block/bong_charge"},
        [cuboid([13.2, 7.5, 6.7], [15.3, 8.5, 9.3], "#charge", uv=full)]))

    # ── Lampara de cultivo ───────────────────────────────────────────────────
    write_json(os.path.join(BLOCK_MODELS, "grow_lamp.json"), {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{NS}:block/grow_lamp"},
    })

    # ── Barril de curado ─────────────────────────────────────────────────────
    write_json(os.path.join(BLOCK_MODELS, "curing_barrel.json"), {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "side": f"{NS}:block/curing_barrel",
            "top": f"{NS}:block/curing_barrel_top",
            "bottom": f"{NS}:block/curing_barrel_top",
        },
    })

    # ── Mesa de liar: tablero sobre cuatro patas ─────────────────────────────
    table_tex = {"top": f"{NS}:block/rolling_table_top",
                 "side": f"{NS}:block/rolling_table_side",
                 "particle": f"{NS}:block/rolling_table_side"}
    table_legs = [
        cuboid([1, 0, 1], [3.5, 11, 3.5], "#side"),
        cuboid([12.5, 0, 1], [15, 11, 3.5], "#side"),
        cuboid([1, 0, 12.5], [3.5, 11, 15], "#side"),
        cuboid([12.5, 0, 12.5], [15, 11, 15], "#side"),
    ]
    table_board = [{
        "from": [0, 11, 0], "to": [16, 13, 16], "shade": True,
        "faces": {
            "up": {"texture": "#top"}, "down": {"texture": "#side"},
            "north": {"texture": "#side"}, "south": {"texture": "#side"},
            "east": {"texture": "#side"}, "west": {"texture": "#side"},
        },
    }]
    write_json(os.path.join(BLOCK_MODELS, "rolling_table.json"),
               model(table_tex, table_legs + table_board, ambient_occlusion=False))

    # Lo cargado, encima del tablero. Son capas aparte para poder combinarlas.
    full = [0, 0, 16, 16]
    layers = {
        # taco de papel en la mitad izquierda
        "rolling_table_paper": ([2, 13.02, 3.5], [7.5, 13.7, 12.5]),
        # monton de hierba en la derecha, un poco mas alto
        "rolling_table_herb": ([8.5, 13.02, 4], [14, 14.0, 12]),
    }
    def layer_model(model_name, texture_name, frm, to):
        write_json(os.path.join(BLOCK_MODELS, model_name + ".json"), model(
            {"layer": f"{NS}:block/{texture_name}", "particle": f"{NS}:block/{texture_name}"},
            [cuboid(frm, to, "#layer", shade=True, uv=full)],
            ambient_occlusion=False))

    paper_from, paper_to = layers["rolling_table_paper"]
    layer_model("rolling_table_paper", "rolling_table_paper", paper_from, paper_to)

    # Una capa de hierba por calidad, para que se vea de que es lo que has puesto.
    herb_from, herb_to = layers["rolling_table_herb"]
    for name, hue in TIERS:
        texture = "rolling_table_herb" if hue is None else f"rolling_table_herb_{name}"
        layer_model(f"rolling_table_herb_{name}", texture, herb_from, herb_to)

    print("Blockstates:")

    # ── Cultivo: multipart por edad (hace falta porque ahora hay quality) ────
    write_json(os.path.join(BLOCKSTATES, "cannabis_crop.json"), {
        "multipart": [
            {"when": {"age": str(age)},
             "apply": {"model": f"{NS}:block/cannabis_crop_stage{age}"}}
            for age in range(8)
        ]
    })

    # ── Secadero: base siempre, contenido segun la fase de secado ────────────
    write_json(os.path.join(BLOCKSTATES, "drying_rack.json"), {
        "multipart": [
            {"apply": {"model": f"{NS}:block/drying_rack"}},
            {"when": {"drying_stage": "1|2|3"}, "apply": {"model": f"{NS}:block/drying_rack_wet"}},
            {"when": {"drying_stage": "4"}, "apply": {"model": f"{NS}:block/drying_rack_dry"}},
        ]
    })

    # ── Bong: cristal siempre, agua y carga segun el estado ──────────────────
    write_json(os.path.join(BLOCKSTATES, "bong.json"), {
        "multipart": [
            {"apply": {"model": f"{NS}:block/bong"}},
            {"when": {"filled": "true"}, "apply": {"model": f"{NS}:block/bong_water"}},
            # Una calidad por valor: si anhades una al enum, sube TIER_COUNT.
            {"when": {"charge": "|".join(str(i) for i in range(1, TIER_COUNT + 1))},
             "apply": {"model": f"{NS}:block/bong_charge"}},
        ]
    })

    write_json(os.path.join(BLOCKSTATES, "grow_lamp.json"), {
        "variants": {"": {"model": f"{NS}:block/grow_lamp"}}
    })

    write_json(os.path.join(BLOCKSTATES, "curing_barrel.json"), {
        "variants": {"": {"model": f"{NS}:block/curing_barrel"}}
    })
    write_json(os.path.join(BLOCKSTATES, "rolling_table.json"), {
        "multipart": [
            {"apply": {"model": f"{NS}:block/rolling_table"}},
            {"when": {"has_paper": "true"},
             "apply": {"model": f"{NS}:block/rolling_table_paper"}},
        ] + [
            {"when": {"has_herb": "true", "herb_tier": str(index)},
             "apply": {"model": f"{NS}:block/rolling_table_herb_{name}"}}
            for index, (name, _) in enumerate(TIERS)
        ]
    })

    print("Modelos de item hechos a mano:")
    joint_item_models()

    print("Hecho.")


if __name__ == "__main__":
    main()
