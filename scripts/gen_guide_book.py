"""Libro de guia de Patchouli (opcional): "HighCraft: Guia de cultivo".

Patchouli lee el libro de data/highcraft/patchouli_books/guide/book.json y las
paginas del paquete de recursos (assets/highcraft/patchouli_books/guide/<idioma>),
asi que hay una carpeta por idioma: en_us, es_es y es_419 (estas dos con su
vocabulario: porro/churro, marihuana/mota). Sin Patchouli nada de esto se carga;
la receta del libro lleva condiciones de carga para los dos loaders.

Uso: python scripts/gen_guide_book.py [--modern]

--modern es para 1.21.2+ (ramas 1.21.11 y 26.x): el cliente ya no recibe las
recetas, asi que las paginas de receta pasan a ser de objeto destacado, y los
ingredientes de la receta del libro van como texto.
"""

from __future__ import annotations

import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "common" / "src" / "main" / "resources"
BOOK = "guide"
BOOK_ID = f"highcraft:{BOOK}"
MODERN = "--modern" in sys.argv


def write(path: Path, payload: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, indent=2, ensure_ascii=False) + "\n", encoding="utf-8", newline="\n")


def text(t: str) -> dict:
    return {"type": "patchouli:text", "text": t}


def spot(item: str, t: str) -> dict:
    return {"type": "patchouli:spotlight", "item": f"highcraft:{item}", "text": t}


def craft(recipe: str, t: str = "") -> dict:
    # Cada receta se llama como el objeto que da.
    if MODERN:
        page = {"type": "patchouli:spotlight", "item": f"highcraft:{recipe}"}
    else:
        page = {"type": "patchouli:crafting", "recipe": f"highcraft:{recipe}"}
    if t:
        page["text"] = t
    return page


# Cada categoria: (id, icono, orden, {idioma: (nombre, descripcion)})
CATEGORIES = [
    ("growing", "cannabis_seed", 0, {
        "en": ("Growing", "Seeds, quality, genetics and where plants grow best."),
        "es": ("Cultivo", "Semillas, calidad, genética y dónde crecen mejor las plantas."),
    }),
    ("processing", "drying_rack", 1, {
        "en": ("Processing", "From fresh leaves to a finished product."),
        "es": ("Procesado", "De la hoja fresca al producto terminado."),
    }),
    ("consuming", "bong", 2, {
        "en": ("Consuming", "Ways to consume, tolerance and the trader."),
        "es": ("Consumo", "Formas de consumir, tolerancia y el comerciante."),
    }),
    ("other_mods", "vaporizer", 3, {
        "en": ("Other Mods", "What changes when other mods are installed."),
        "es": ("Otros mods", "Lo que cambia si tienes otros mods instalados."),
    }),
]

ES_ES = {"joint": "porro", "joints": "porros", "weed": "marihuana", "Weed": "Marihuana", "table": "Mesa de Liar"}
ES_419 = {"joint": "churro", "joints": "churros", "weed": "mota", "Weed": "Mota", "table": "Mesa para Armar"}


def entries_en() -> list[tuple[str, str, str, int, list[dict]]]:
    """(categoria, id, icono, orden, paginas) con el nombre como primera clave."""
    return [
        ("growing", "quality", "cannabis_seed", 0, "Seeds and Quality", [
            text("Every plant has a $(item)quality$(): Normal, Premium, Primo or Legendary. Better quality means a "
                 "longer, stronger effect.$(br2)A ripe plant next to another ripe plant of equal or better quality "
                 "slowly climbs one quality step: about one minute to Premium, two to Primo and three to Legendary."),
            text("$(item)Primo$() and $(item)Legendary$() need an indoor grow: no open sky above the plant.$(br2)"
                 "Harvesting still has a small chance to mutate, so keep an eye on your crop. The curing barrel can "
                 "raise dried bud up to Primo, but $(item)Legendary$() only comes from growing it."),
        ]),
        ("growing", "genetics", "cannabis_seed", 1, "Genetics and Strains", [
            text("Seeds carry three traits: $(item)vigor$() (growth speed), $(item)yield$() (leaves per harvest) and "
                 "$(item)potency$() (better leaves, faster crossbreeding).$(br2)When a plant is planted it becomes "
                 "male or female. You can see which once it flowers."),
            text("Flowering males pollinate females within 6 blocks. A pollinated female drops seeds that mix both "
                 "parents' traits, with small mutations."),
            text("Seeds also have a $(item)strain$():$(li)$(item)Indica$() grows 25% faster.$(li)$(item)Sativa$() "
                 "grows 20% slower but drops one more leaf.$(li)$(item)Hybrid$() is in between.$(br)Indica crossed "
                 "with Sativa gives Hybrid. Plain seeds roll a random strain when planted."),
        ]),
        ("growing", "grow_lamp", "grow_lamp", 2, "Grow Lamp", [
            spot("grow_lamp", "Speeds up plants around it and gives full light, so you can grow underground. "
                 "It works on any crop."),
            text("The lamp has two cycles. By default it runs the $(item)growth$() cycle: plants under it stay "
                 "vegetative and may gain yield. A $(item)redstone$() signal switches it to $(item)bloom$(), "
                 "and plants flower."),
            craft("grow_lamp"),
        ]),
        ("growing", "soil", "hydroponic_tray", 3, "Rich Soil and Hydroponics", [
            spot("rich_soil", "Crops grow faster on rich soil than on wet farmland."),
            craft("rich_soil"),
            spot("hydroponic_tray", "Fill it with a water bucket and it feeds the crop even better than rich soil. "
                 "The water is never used up. Without water it counts as dry farmland."),
            craft("hydroponic_tray"),
        ]),
        ("processing", "drying_rack", "drying_rack", 0, "Drying Rack", [
            spot("drying_rack", "Right-click to open it. Four racks hold up to 16 leaves each, and the dried "
                 "product drops into the row of slots below."),
            text("$(item)In full sun$() leaves dry fast, but each step may lose a quality. $(item)In the shade$() "
                 "they dry slower and keep it.$(br2)Take the product out: if it stays on the rack it over-dries and "
                 "loses quality. Hoppers can fill and empty the rack, and comparators read it."),
            text("A furnace also dries leaves, without the sun or shade rules."),
            craft("drying_rack"),
        ]),
        ("processing", "curing", "curing_barrel", 1, "Curing Barrel", [
            spot("curing_barrel", "Put dried {weed} in and wait a few in-game days: it comes out one quality "
                 "better, up to Primo.$(br)Sneak and right-click to take everything back."),
            craft("curing_barrel"),
        ]),
        ("processing", "rolling", "rolling_table", 2, "Rolling", [
            spot("rolling_table", "Load dried {weed} and paper. The table rolls three {joints} per unit instead "
                 "of two, and you can mix qualities: the result is the average."),
            craft("rolling_table"),
            craft("weed_joint", "Rolling by hand at a crafting table also works."),
            craft("blunt"),
        ]),
        ("processing", "edibles", "cannabis_brownie", 3, "Butter, Food and Tea", [
            text("A $(item)cauldron with water over a fire$() turns dried {weed} into two cannabis butters.$(br2)"
                 "Butter makes brownies and cookies. Edibles take a while to kick in."),
            craft("cannabis_cookie"),
            spot("cannabis_tea", "Three glass bottles, a water bucket and a dried bud make three teas. Drink it like "
                 "a potion; it kicks in faster than food and gives the bottle back."),
        ]),
        ("consuming", "smoking", "weed_joint", 0, "Smoking", [
            text("Use a {joint}, the blunt or a loaded pipe to smoke. The quality sets how long the effect lasts."
                 "$(br2)Holding a $(item)filter$() in your off hand uses it up: the effect is 25% shorter, but "
                 "without the first hit and with half the side effects."),
            craft("wood_pipe"),
            craft("filter_tip"),
        ]),
        ("consuming", "bong", "bong", 1, "Bong and Vaporizer", [
            spot("bong", "Fill it with water and load it with dried {weed}. Everyone nearby gets the effect. "
                 "Each hit adds two tolerance points."),
            craft("bong"),
            spot("vaporizer", "Load a dried bud and take three puffs. A softer effect that reaches only you."),
            craft("vaporizer"),
        ]),
        ("consuming", "tolerance", "legendary_joint", 2, "Tolerance and Comedown", [
            text("Every use adds $(item)tolerance$(). Each point makes the effect 6% shorter, and one point goes "
                 "away every half day.$(br2)Past a limit, smoking adds extra side effects. When the effect ends "
                 "there is a short comedown; higher qualities soften it."),
        ]),
        ("consuming", "trader", "drying_rack", 3, "The Trader", [
            text("A villager who takes a drying rack as a workstation becomes the trader. They buy leaves and sell "
                 "seeds, tools and finished products.$(br2)Prices change every day, and a quality you sell a lot "
                 "of gets more expensive for a while."),
        ]),
        ("other_mods", "create", "vaporizer", 0, "Create", [
            text("With $(item)Create$():$(li)A $(item)heated mixer$() makes two butters from dried {weed} and a "
                 "bucket of water.$(li)A $(item)mixer$() makes brownies from butter, cocoa, sugar and wheat."
                 "$(li)Bulk blasting with an encased fan dries leaves like a furnace."),
        ]),
        ("other_mods", "more", "cannabis_brownie", 1, "Other Mods", [
            text("$(item)Farmer's Delight$(): the cooking pot makes butter (dried {weed} and milk) and brownies."
                 "$(br2)$(item)JEI, REI and EMI$() list every process. $(item)Jade, WTHIT and The One Probe$() "
                 "show what each block is doing. $(item)CC: Tweaked$() computers can read the drying rack, the "
                 "barrel and the lamp."),
        ]),
    ]


# Traducciones: mismo orden que entries_en, solo nombre y textos de pagina.
ES = {
    "quality": ("Semillas y calidad", [
        "Cada planta tiene una $(item)calidad$(): Normal, Premium, Primo o Legendaria. Mejor calidad significa un "
        "efecto más largo y fuerte.$(br2)Una planta madura junto a otra madura de calidad igual o mejor sube "
        "despacio un paso: un minuto hasta Premium, dos hasta Primo y tres hasta Legendaria.",
        "$(item)Primo$() y $(item)Legendaria$() necesitan cultivo de interior: sin cielo abierto encima.$(br2)"
        "Al cosechar aún puede haber una pequeña mutación. El barril de curado sube la {weed} seca hasta Primo, "
        "pero la $(item)Legendaria$() solo se consigue cultivando.",
    ]),
    "genetics": ("Genética y variedades", [
        "Las semillas llevan tres rasgos: $(item)vigor$() (velocidad), $(item)rendimiento$() (hojas por cosecha) y "
        "$(item)potencia$() (mejores hojas y cruce más rápido).$(br2)Al plantarse, la planta es macho o hembra. "
        "Se ve cuando florece.",
        "Los machos en flor polinizan a las hembras a 6 bloques. Una hembra polinizada suelta semillas que mezclan "
        "los rasgos de los dos, con pequeñas mutaciones.",
        "Las semillas también tienen $(item)variedad$():$(li)$(item)Índica$() crece un 25% más rápido."
        "$(li)$(item)Sativa$() crece un 20% más lento pero suelta una hoja más.$(li)$(item)Híbrida$() queda en "
        "medio.$(br)Índica con Sativa da Híbrida. Las semillas sin rasgos sacan una variedad al azar al plantarse.",
    ]),
    "grow_lamp": ("Lámpara de cultivo", [
        "Acelera las plantas de alrededor y da luz completa, así que se puede cultivar bajo tierra. Sirve para "
        "cualquier cultivo.",
        "La lámpara tiene dos ciclos. Por defecto va en $(item)crecimiento$(): las plantas debajo no florecen y "
        "pueden ganar rendimiento. Una señal de $(item)redstone$() la pasa a $(item)floración$() y las plantas "
        "florecen.",
        "",
    ]),
    "soil": ("Sustrato e hidroponía", [
        "Los cultivos crecen más rápido sobre sustrato abonado que sobre tierra de cultivo húmeda.",
        "",
        "Llénala con un cubo de agua y alimenta el cultivo aún mejor que el sustrato. El agua no se gasta. Sin agua "
        "cuenta como tierra seca.",
        "",
    ]),
    "drying_rack": ("Secadero", [
        "Clic derecho para abrirlo. Cuatro bandejas con hasta 16 hojas cada una; el producto seco cae a la fila "
        "de abajo.",
        "$(item)A pleno sol$() seca rápido, pero cada paso puede perder calidad. $(item)A la sombra$() va más "
        "lento y la conserva.$(br2)Recoge el producto: si se queda, se pasa y pierde calidad. Las tolvas lo "
        "llenan y vacían, y los comparadores lo leen.",
        "Un horno también seca hojas, sin las reglas de sol y sombra.",
        "",
    ]),
    "curing": ("Barril de curado", [
        "Mete {weed} seca y espera unos días de juego: sale una calidad mejor, hasta Primo.$(br)Agachado y clic "
        "derecho para sacarlo todo.",
        "",
    ]),
    "rolling": ("Armar {joints}", [
        "Carga {weed} seca y papel. La mesa saca tres {joints} por unidad en vez de dos, y puedes mezclar "
        "calidades: sale la media.",
        "",
        "También se puede hacer a mano en la mesa de crafteo.",
        "",
    ]),
    "edibles": ("Mantequilla, comida y té", [
        "Un $(item)caldero con agua sobre fuego$() convierte la {weed} seca en dos mantequillas.$(br2)Con "
        "mantequilla se hacen brownies y galletas. La comida tarda en hacer efecto.",
        "",
        "Tres botellas, un cubo de agua y un cogollo seco dan tres tés. Se bebe como una poción; hace efecto antes "
        "que la comida y devuelve la botella.",
    ]),
    "smoking": ("Fumar", [
        "Usa un {joint}, el blunt o una pipa cargada. La calidad marca cuánto dura el efecto.$(br2)Con un "
        "$(item)filtro$() en la otra mano se gasta: el efecto dura un 25% menos, pero sin el golpe inicial y con "
        "la mitad de efectos secundarios.",
        "",
        "",
    ]),
    "bong": ("Bong y vaporizador", [
        "Llénalo de agua y cárgalo con {weed} seca. Todos los que estén cerca reciben el efecto. Cada calada suma "
        "dos puntos de tolerancia.",
        "",
        "Carga un cogollo seco y da tres caladas. Un efecto más suave que solo te afecta a ti.",
        "",
    ]),
    "tolerance": ("Tolerancia y bajón", [
        "Cada consumo suma $(item)tolerancia$(). Cada punto acorta el efecto un 6%, y se pierde un punto cada "
        "medio día.$(br2)Pasado un límite, fumar añade efectos secundarios. Al terminar el efecto llega un bajón "
        "corto; las calidades altas lo suavizan.",
    ]),
    "trader": ("El comerciante", [
        "Un aldeano que toma un secadero como puesto de trabajo se vuelve comerciante. Compra hojas y vende "
        "semillas, herramientas y producto terminado.$(br2)Los precios cambian cada día, y la calidad que más "
        "vendes se encarece un tiempo.",
    ]),
    "create": ("Create", [
        "Con $(item)Create$():$(li)La $(item)mezcladora calentada$() hace dos mantequillas con {weed} seca y un "
        "cubo de agua.$(li)La $(item)mezcladora$() hace brownies con mantequilla, cacao, azúcar y trigo."
        "$(li)El ventilador con lava seca las hojas como un horno.",
    ]),
    "more": ("Otros mods", [
        "$(item)Farmer's Delight$(): la olla hace mantequilla ({weed} seca y leche) y brownies.$(br2)"
        "$(item)JEI, REI y EMI$() muestran cada proceso. $(item)Jade, WTHIT y The One Probe$() dicen qué hace "
        "cada bloque. Los ordenadores de $(item)CC: Tweaked$() leen el secadero, el barril y la lámpara.",
    ]),
}


def fill(s: str, words: dict[str, str]) -> str:
    for k, v in words.items():
        s = s.replace("{" + k + "}", v)
    return s


def write_language(folder: str, lang: str, words: dict[str, str]) -> None:
    base = RES / "assets" / "highcraft" / "patchouli_books" / BOOK / folder
    for cat, icon, order, names in CATEGORIES:
        name, desc = names[lang]
        write(base / "categories" / f"{cat}.json",
              {"name": name, "description": desc, "icon": f"highcraft:{icon}", "sortnum": order})
    for cat, eid, icon, order, name, pages in entries_en():
        if MODERN and eid == "create":
            continue  # Create solo existe para 1.21.1
        out = []
        if lang == "es":
            name, texts = ES[eid]
            assert len(texts) == len(pages), eid
            for page, t in zip(pages, texts, strict=True):
                page = dict(page)
                if t:
                    page["text"] = t
                else:
                    page.pop("text", None)
                out.append(page)
        else:
            out = pages
        out = [{k: (fill(v, words) if isinstance(v, str) else v) for k, v in p.items()} for p in out]
        write(base / "entries" / cat / f"{eid}.json",
              {"name": fill(name, words), "icon": f"highcraft:{icon}", "category": f"highcraft:{cat}",
               "sortnum": order, "pages": out})


def main() -> None:
    write(RES / "data" / "highcraft" / "patchouli_books" / BOOK / "book.json", {
        "name": "highcraft.guide.name",
        "landing_text": "highcraft.guide.landing",
        "subtitle": "HighCraft: Mental Journey",
        "model": "patchouli:book_green",
        "book_texture": "patchouli:textures/gui/book_green.png",
        "use_resource_pack": True,
        "i18n": True,
        "show_progress": False,
    })
    shutil.rmtree(RES / "assets" / "highcraft" / "patchouli_books", ignore_errors=True)
    write_language("en_us", "en", {"joint": "joint", "joints": "joints", "weed": "weed", "Weed": "Weed"})
    write_language("es_es", "es", ES_ES)
    write_language("es_419", "es", ES_419)
    # El libro se hace con un libro y una semilla; solo existe con Patchouli instalado.
    write(RES / "data" / "highcraft" / "recipe" / "compat" / "patchouli" / "guide_book.json", {
        "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["patchouli"]}],
        "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "patchouli"}],
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": (["minecraft:book", "highcraft:cannabis_seed"] if MODERN
                        else [{"item": "minecraft:book"}, {"item": "highcraft:cannabis_seed"}]),
        "result": {"count": 1, "id": "patchouli:guide_book", "components": {"patchouli:book": BOOK_ID}},
    })
    print("guide book written")


if __name__ == "__main__":
    main()
