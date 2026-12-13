# HighCraft: Mental Journey — versión multiloader

Refactor del mod original de Fabric 1.21.1 a un proyecto **multiloader**: un único
código fuente que se compila a la vez para **Fabric** y para **NeoForge**, ambos en
Minecraft 1.21.1, más una tanda de contenido nuevo.

**Esta rama (`port/26.x`) es la de Minecraft 26.1, 26.2, 26.3 y 26.4** (Java 25). Una sola
rama para las cuatro: lo que cambia entre ellas vive en carpetas por versión (ver
"Varias versiones de 26.x"). 1.21.1 está en `release/1.21.x` y 1.21.11 en `release/1.21.11`.

El proyecto original sigue intacto en `../HighCraft_Mental_Journey`.

## Ramas y versiones de Minecraft

Desde la 2.1.0 el mismo contenido se mantiene en tres ramas:

| Rama | Minecraft | Notas |
|---|---|---|
| `release/1.21.x` | 1.21.1 | Fabric + NeoForge |
| `release/1.21.11` | 1.21.11 | Fabric + NeoForge |
| `port/26.x` | 26.1–26.4 | elige con `-Pmc=26.x`; ajustes en `versions/<v>.properties` |

Los cambios de contenido se hacen en `release/1.21.11` y se fusionan en las
otras dos. Lo que cambia la API se adapta en cada rama.

---

## Estructura

```
HighCraft_Multiloader/
├── common/
│   ├── src/main/java        Todo el mod (33 clases). Se compila contra Minecraft
│   │                        "pelado", con los mappings oficiales de Mojang.
│   ├── src/main/resources   Assets hechos a mano: texturas, blockstates,
│   │                        modelos de bloque, idiomas, worldgen.
│   ├── src/generated/<v>    Salida de `runDatagen`, una por version. NO editar a mano.
│   ├── src/compat/<v>       Codigo y datos que cambian entre versiones de 26.x.
│   └── src/test/java        Tests (21).
├── fabric/                  Pegamento de Fabric (8 clases, 4 de ellas datagen).
├── neoforge/                Pegamento de NeoForge (3 clases).
├── scripts/                 Generadores de texturas y de modelos de bloque.
└── gradle.properties        Todas las versiones, en un solo sitio.
```

`common` **no** se publica como librería aparte: sus fuentes se compilan dentro de
cada jar. El jugador instala un único archivo y no necesita ninguna dependencia
extra (nada de Architectury API).

### Qué está duplicado por loader, y por qué

Solo seis cosas. Todas porque cada loader las resuelve de forma distinta:

| Cosa | Fabric | NeoForge |
|---|---|---|
| Volcar los registros | `Registry.register` al arrancar | dentro de `RegisterEvent` |
| Pestaña del creativo | `FabricItemGroup.builder()` | `CreativeModeTab.builder()` |
| Cannabis silvestre | `BiomeModifications` (código) | `biome_modifier` (JSON) |
| Puesto del aldeano | `PoiHelper` (en 26.4, a mano) | `PoiType` en `RegisterEvent` |
| HUD | `HudElementRegistry` | `RenderGuiEvent` / `RenderHudEvent` (26.4) |

Los trueques del aldeano son datos desde 26.1 (`villager_trade`, `trade_set`), iguales en
los dos loaders: los escribe `scripts/gen_trades.py`. La capa de render (cutout o
translucida) sale de la transparencia de la textura, sin codigo.

Más `Platform.java`, un único punto de extensión para construir `BlockEntityType`
(su constructor pide una interfaz que vanilla deja con visibilidad de paquete).

Todo lo demás —lógica de juego, bloques, items, efectos, config, recetas,
modelos, texturas, idiomas— vive una sola vez en `common`.

### Varias versiones de 26.x

`./gradlew -Pmc=<v>` lee `versions/<v>.properties` por encima de `gradle.properties`
(versiones de Minecraft, loaders, Jade y JEI). Lo que cambia entre versiones:

- `common/src/compat/<v>/java/.../compat/Mc.java`: APIs de vanilla que cambian de nombre
  (pantalla, HUD, codec de bloques, bonemeal, compost, sonidos, piston).
- `common/src/compat/<v>/resources`: el worldgen del cannabis silvestre (26.3 cambia el formato).
- `fabric/src/compat/<v>`: HUD, puesto del aldeano y la base del datagen (`CompatRecipeProvider`,
  `CompatBlockLoot`).
- `neoforge/src/compat/<v>`: el evento del HUD.
- `common/src/generated/<v>`: la salida del datagen.

---

## Compilar y jugar

```bash
./gradlew build            # 26.2 (la de gradle.properties)
./gradlew build -Pmc=26.4  # cualquier otra: 26.1, 26.3, 26.4
```

Jars en `fabric/build/libs/` y `neoforge/build/libs/` (ignora los `-sources`).

```bash
./gradlew :fabric:runClient
```
```bash
./gradlew :neoforge:runClient
```

Los `runClient`/`runServer` de NeoForge copian antes Jade a `neoforge/run/mods`
(tarea `installTestMods`) para poder probar la integración. NeoForge no carga un
mod solo por estar en el classpath: tiene que estar en la carpeta `mods`.

Tests:

```bash
./gradlew test
```

### Regenerar assets

Modelos de item, recetas, loot tables y `en_us.json` los genera el datagen:

```bash
./gradlew :fabric:runDatagen
```

Una vez por version (`-Pmc=26.1` ... `-Pmc=26.4`): el formato de recetas y loot cambia.

**Escribe en `common/src/generated/<version>` y borra de esa carpeta todo lo que no
genere él mismo.** Por eso está separada de `src/main/resources`. No metas nada a
mano ahí.

No lo ejecutes en la misma invocación que `build`: el datagen escribe en una
carpeta de fuentes mientras `sourcesJar` la está leyendo y chocan. Primero uno,
luego el otro.

Texturas, modelos de bloque y blockstates los generan dos scripts de Python
(necesitan Pillow):

```bash
python scripts/gen_textures.py
```
```bash
python scripts/gen_models.py
```

## Subir de versión de Minecraft

Casi todo se toca en `gradle.properties`: `minecraft_version`, `neoform_version`,
`parchment_version`, `fabric_loader_version`, `fabric_api_version` y
`neoforge_version`. Lo que quede por arreglar estará en `common`, no en los
módulos de loader.

---

## Contenido nuevo respecto al original

- **Cuarta calidad: Legendary.** Dorada, la más potente.
- **Genética del cultivo.** La planta guarda su calidad. Una planta madura junto a
  otra madura de calidad igual o mejor puede subir de calidad con el tiempo, así
  que las calidades altas se cultivan (normal → premium → primo → legendary) en
  vez de depender solo de la suerte al cosechar. Queda un 8 % de mutación al
  recolectar para que siga habiendo sorpresas.
- **Lámpara de cultivo.** Bloque con `BlockEntity` que acelera el crecimiento en un
  radio y da luz 15, así que se puede cultivar bajo tierra. Funciona con cualquier
  planta, no solo con el cannabis.
- **Aldeano traficante.** Profesión propia con el secadero como puesto de trabajo y
  cinco niveles de trueques: compra hojas, vende semillas, secadero, bong, lámpara
  y producto acabado.
- **Bajón.** Al terminarse el colocón llegan unos segundos de hambre, lentitud y
  debilidad. Las calidades altas lo suavizan.
- **Penalización por abuso.** A partir de cierta tolerancia (configurable) fumar
  añade efectos negativos extra, además de acortar el colocón.
- **Aviso de tolerancia** en la barra de acción al consumir.
- **Tinte verde en pantalla** mientras estás colocado, con pulso y desvanecido al
  final. Sin mixins: es un degradado en el HUD, así que no se pelea con shaders.
- **Tooltips** con la calidad, la duración estimada y qué hacer con cada item.
- **Configuración propia** en `config/highcraft.json`: tolerancia, duraciones,
  radio del bong, cruce, lámpara y overlay. Los valores absurdos se recortan solos.
- **El secadero y el bong ahora se ven por dentro**: modelos 3D propios, el
  secadero enseña las hojas secándose y luego el producto seco, y el bong muestra
  el agua y la carga.
- **Texturas de verdad.** 15 de las 28 texturas del original eran PNG de **1×1
  píxel**: el blunt, el bong, la pipa, el secadero, los brownies y todas las
  variantes premium y primo se veían como un píxel estirado. Ahora hay 41 texturas
  dibujadas, más la del aldeano.
- **Faltaba la fase 4 del cultivo** (`cannabis_crop_stage4.png`); el blockstate
  reutilizaba la fase 3. Ya está.
- **es_es y es_419 diferenciados** (porro/churro, marihuana/mota, colocado/volado)
  en vez de ser dos archivos idénticos.
- **El sitio del secadero importa.** A pleno sol seca rápido pero cada avance
  puede estropear una calidad; a la sombra va más lento y la conserva. Jade dice
  en cuál de los dos está.
- **Sobresecado.** Una vez seco, si no lo recoges se va pasando y pierde calidad
  (nunca por debajo de la normal). Ya no puedes plantar y olvidarte.
- **Barril de curado.** Segunda fase tras el secado: metes marihuana seca, esperan
  unos días de juego y sale una calidad mejor. Tope en primo a propósito —
  legendary solo se consigue cruzando plantas.
- **Mesa de liar.** El sitio propio de la preparación, que antes no tenía ninguno.
  Rinde 3 porros por unidad en vez de 2, y deja **mezclar calidades**: el
  resultado sale de la media, así que puedes estirar la buena con la mala. El
  papel y la marihuana cargados **se ven encima de la mesa**, y agachado + clic
  derecho recupera todo lo que lleve (también funciona en el barril).
- **Mantequilla de cannabis.** Se cuece en un caldero con agua puesto **al fuego**.
  La cadena pasa a ser hoja → seca → mantequilla → comida, y da dos comidas
  (brownie y galleta) en vez de una.
- **Filtros.** Llevándolo en la mano secundaria al fumar: se gasta, corta el
  colocón un 25 % y a cambio quita el golpe inicial y reduce a la mitad los
  efectos negativos.
- **El producto acabado apila de 16**, no de 64: porros, blunt, mantequilla,
  brownies, galletas, filtros y el bong. Abastecer una partida larga ocupa
  inventario. Está en la constante `PRODUCT_STACK` de `ModItems`.
- **El efecto `high` tiene icono propio** (18×18 en `textures/mob_effect/`).
  Antes salía la textura rosa y negra en la lista de efectos.
- **El tinte de pantalla escala con la pureza**: la calidad normal da el verde
  base y, según sube, gana opacidad *y* el tono vira a un verde más puro
  (`#4CAF50` → `#1FE023`).
- **Compostable**: hojas, marihuana seca y semillas valen en la compostera, y las
  calidades altas compostan algo mejor.
- **Ocho avances propios**: semilla → primera cosecha → secado → primer porro,
  más bong, lámpara, primer trueque con el traficante y el reto de llegar a
  legendary.
- **JEI y EMI** (opcionales): categoría **HighCraft: Procesado** con los 14 pasos
  que no son recetas de vanilla (secadero, barril, caldero y mesa de liar, cada
  uno en sus cuatro calidades), con entradas → bloque → resultado y una línea
  explicando la mecánica. El bong y el filtro, que no producen ningún item, van
  como páginas de información. El secadero además figura como estación de la
  categoría de fundición.
  La lista de procesos se escribe una sola vez (`compat/CannabisProcess`) y la
  pintan los dos plugins: añadir un paso aparece en JEI y EMI a la vez.
- **Integración con [Jade](https://modrinth.com/mod/jade)** (opcional): el bong
  dice si tiene agua y con qué calidad está cargado; el secadero, el progreso y si
  está al sol o a la sombra; el cultivo, su calidad y si aún puede mejorar
  cruzándose; el barril, cuánto lleva dentro, el porcentaje de curado y lo que
  falta **en días de juego y en minutos de reloj**; y la mesa, las cantidades de
  papel y marihuana con los porros y la calidad que saldrían.
  Barril y mesa guardan sus datos en el `BlockEntity`, que el cliente no conoce,
  así que usan un `IServerDataProvider`. El código está en `common/.../compat/jade`
  y solo lo carga Jade: sin Jade instalado ni se toca.

---

## Errores del original corregidos

1. **La tolerancia no funcionaba.** `ToleranceHelper` creaba un `NbtCompound`
   vacío, le volcaba los datos del jugador y luego escribía en ese compuesto
   temporal, que se tiraba al salir del método. Ni leía ni guardaba: la tolerancia
   era siempre 0 y el colocón duraba siempre lo mismo. Ahora es un `SavedData` del
   mundo, con tests.

2. **El brownie usaba `Thread.sleep`.** Lanzaba un hilo nuevo por cada brownie que
   dormía 5 segundos reales. No se pausaba con el juego, no respetaba el tick rate
   y podía aplicar el efecto después de cerrar el mundo. Ahora hay un
   `ServerScheduler` que va al ritmo de los ticks del servidor.

3. **Las partículas del bong no las veía nadie.** Se llamaba a `world.addParticle`
   desde el servidor, donde no hace nada. Ahora se envían con `sendParticles`.

4. **El bong ignoraba la calidad.** Aceptaba marihuana seca premium o primo pero
   siempre daba efecto de calidad normal.

5. **La pipa tiraba del inventario en silencio.** Además de aceptar solo calidad
   normal, no había forma de saber si estaba cargada ni con qué. Ahora funciona en
   dos pasos como el bong: clic derecho la carga con la mejor calidad que lleves
   —se ve en la cazoleta del propio item y en el tooltip— y mantener clic la fuma.
   La calidad cargada se guarda en un `DataComponentType` propio.

6. **El secadero hacía random tick siempre**, incluso vacío o ya terminado.

7. **La config volvía a valores viejos.** Encontrado por un test: si el archivo no
   existía, `load` se quedaba con lo que hubiera en memoria en vez de volver a los
   valores de fábrica.

8. **El secadero y el bong eran cubos macizos para el juego.** No tenían
   `getShape`, así que pese a ser una celosía y un cristal bloqueaban la luz del
   cielo y se quedaban en sombra. Ahora tienen su forma real y
   `propagatesSkylightDown`.

9. **La calidad legendary crasheaba el servidor.** Al añadir la cuarta calidad no
   se ampliaron las propiedades `leaf_type` y `charge`, que iban de 0 a 3: cargar
   algo legendary lanzaba `Cannot set property leaf_type to 4`. Ahora el rango sale
   del propio enum y hay un test de regresión (`TierPropertyRangeTest`) que falla
   si se añade una calidad sin ampliarlo.

## Simplificaciones

- `SmokableJoint`, `PremiumJoint`, `PrimoJoint` y `Blunt` eran cuatro clases que
  solo cambiaban dos números → una sola `SmokeableItem` parametrizada.
- El enum `CannabisTier` concentra todo lo que distingue una calidad de otra. Los
  `if (stack.isOf(X) || stack.isOf(Y) || stack.isOf(Z))` repartidos por los bloques
  ahora son `ModItems.tierOfDried(stack)`. **Añadir una calidad nueva es una línea
  de Java más sus texturas**: items, modelos, recetas y loot salen solos.
- La aplicación de efectos estaba duplicada en tres sitios → `CannabisEffects.applyHigh`.
- Se borraron los mixins de ejemplo vacíos, el datagenerator de cliente vacío y dos
  tag providers idénticos y vacíos.

## Nota sobre compatibilidad

Los ids de bloques e items son todos los mismos, así que un mundo del mod original
se abre sin perder nada. Dos cambios que sí se notan:

- La clave de traducción de la pestaña pasó de `itemGroup.highcraft.titleGroup` a
  `itemGroup.highcraft.main`.
- El cultivo tiene una propiedad nueva (`quality`) y el bong cambió el booleano
  `loaded` por un entero `charge`. Las plantas y bongs que ya estuvieran colocados
  se quedan en el valor por defecto (calidad normal, sin carga).

---

## Verificación hecha

- `./gradlew build`: compilan los tres módulos para los dos loaders.
- `./gradlew test`: **25 tests, todos en verde** (calidades, tolerancia, config y
  rangos de las propiedades por calidad).
- Servidor dedicado de **Fabric**: arranca, registra las 29 entradas, carga 1308
  recetas y aplica las modificaciones a 5 biomas. Sin errores.
- Servidor dedicado de **NeoForge**: arranca igual, sin errores.

Lo que **no** está probado es el apartado visual en el cliente: modelos, texturas,
pestaña del creativo, tooltips y el tinte de pantalla requieren abrir el juego a
mano. Las texturas sí se revisaron una a una en una hoja de contacto.
