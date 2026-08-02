# Ideas y siguientes pasos

## Ya hecho

De la lista original quedó implementado casi todo:

- [x] Cuarta calidad (Legendary)
- [x] Textura de la fase 4 del cultivo — y las 15 texturas que eran de 1×1 píxel
- [x] Tooltips con calidad y duración
- [x] El secadero y el bong se ven por dentro (modelos 3D y estados)
- [x] Aviso de tolerancia
- [x] Efectos por tolerancia alta
- [x] Bajón al terminarse el colocón
- [x] Aldeano traficante con puesto de trabajo propio
- [x] Lámpara de cultivo (primer `BlockEntity` del mod)
- [x] Genética de las plantas (cruce entre plantas maduras)
- [x] Configuración propia en JSON
- [x] Datagen recuperado, solo en el módulo de Fabric
- [x] Efecto visual del colocón — resuelto **sin mixins**, como degradado en el HUD
- [x] Tests (21) para calidades, tolerancia y config
- [x] es_es y es_419 diferenciados
- [x] Integración con Jade (bong, secadero y cultivo)
- [x] Compostable en la compostera
- [x] Avances propios (8, con su árbol)
- [x] JEI y EMI: el secadero como estación de la categoría de fundición

## Lo que quedó fuera, y por qué

**Sonidos propios.** Registrar `SoundEvent` es trivial y va en `common` igual que
todo lo demás, pero hacen falta archivos `.ogg` de verdad. Ahora mismo todo usa
sonidos de vanilla reaprovechados.

Requisitos: **`.ogg` (Vorbis), mono** —en estéreo Minecraft no los atenúa con la
distancia— y 44,1 kHz. Van en `common/src/main/resources/assets/highcraft/sounds/`.

**Ya integrados** (4 de 13):

| Archivo | Cuándo suena | Duración final |
|---|---|---|
| `smoke_inhale.ogg` | Al empezar la calada, una sola vez | 3,08 s |
| `smoke_exhale.ogg` | Al terminar de fumar | 0,95 s |
| `bong_bubble.ogg` | Usar el bong | 1,67 s |
| `rolling.ogg` | Liar en la mesa | 2,24 s |

Los originales (wav/flac) están en `scripts/sounds_src/` y se convierten con
`python scripts/gen_sounds.py`, que pasa a mono, remuestrea a 44,1 kHz, recorta
el silencio de los extremos, iguala el volumen y aplica un fundido de 12 ms.

Faltan, prioridad alta:

| Archivo | Cuándo suena | Duración | Sonido vanilla actual |
|---|---|---|---|
| `herb_rustle.ogg` | Cargar bong, secadero o pipa | 0,5 s | `GRASS_PLACE` |

Faltan, bloques:

| Archivo | Cuándo suena | Duración | Sonido vanilla actual |
|---|---|---|---|
| `drying_done.ogg` | El secadero termina | 1 s | `GRASS_BREAK` |
| `overdried.ogg` | Se pasa de seco y pierde calidad | 0,8 s | `FIRE_EXTINGUISH` |
| `curing_done.ogg` | El barril termina de curar | 1,5 s, campanilla | *ninguno* |
| `butter_simmer.ogg` | Cocer mantequilla en el caldero | 1,5 s | `BREWING_STAND_BREW` |

Prioridad baja, remate:

| Archivo | Cuándo suena | Duración | Sonido vanilla actual |
|---|---|---|---|
| `crossbreed.ogg` | Una planta sube de calidad | 1 s, tintineo | *ninguno* |
| `grow_lamp_hum.ogg` | Zumbido de la lámpara | 2–3 s, en bucle | *ninguno* |
| `trader_work.ogg` | El aldeano traficante trabajando | 1 s | `VILLAGER_WORK_FARMER` |
| `pipe_empty.ogg` | Fumar sin material | 0,5 s | `FIRE_EXTINGUISH` |

Son opcionales e independientes: lo que no esté se queda con su sonido de
vanilla. Buscarlos en freesound.org o Pixabay Audio filtrando por **CC0 o CC-BY**
(el mod es CC-BY-NC-SA, así que evita licencias más restrictivas).

Para añadir uno nuevo: dejar el original en `scripts/sounds_src/`, añadirlo al
diccionario `SOUNDS` de `gen_sounds.py`, ejecutarlo, y luego una constante en
`ModSounds`, una entrada en `sounds.json`, su subtítulo en `LanguageGen` y
cambiar la llamada a `SoundEvents.*` correspondiente.

**GUI del secadero con inventario.** Se descartó a propósito: ahora el secadero
enseña su contenido en el propio bloque, que resuelve el mismo problema (saber qué
hay dentro y si está listo) sin abrir una pantalla. Si aun así la quieres, hace
falta `MenuType` + `AbstractContainerScreen` + una textura de GUI, y el registro de
pantallas sí difiere entre loaders (`MenuScreens.register` en Fabric,
`RegisterMenuScreensEvent` en NeoForge).

**Estructura "casa del cultivador".** Necesita archivos `.nbt` de estructura, que
se construyen dentro del juego con bloques de estructura y se exportan. No es algo
que se pueda escribir a mano.

**Sistema de economía con precios que fluctúan.** El aldeano traficante ya cubre
comprar y vender. Un mercado con precios variables es un diseño abierto (¿qué hace
subir el precio? ¿es por mundo o por jugador?) que conviene decidir antes de
programarlo.

**Distorsión de pantalla tipo shader.** El tinte del HUD da el efecto sin tocar el
render. Una distorsión de verdad sí necesita mixins al pipeline de render, y hay
que declararlos por separado en `fabric.mod.json` y en `neoforge.mods.toml`.

---

## Problema de diseño resuelto

**Las semillas ya heredan la calidad.** Antes cruzabas plantas hasta legendary,
cosechabas, replantabas y volvías a normal: toda la genética había que rehacerla.
Ahora la semilla lleva un componente `highcraft:seed_tier` y la planta nace con
esa calidad, así que una línea genética buena se conserva entre cosechas y entre
partidas.

Detalles de la implementación:

- Romper la planta **madura** suelta semillas de su misma calidad (loot table con
  `set_components` por cada calidad).
- Romperla **en verde** suelta una semilla corriente: pierdes la línea genética,
  que es el castigo por cosechar antes de tiempo.
- La receta de crafteo sigue dando semilla normal, que es el punto de entrada.
- Las semillas de calidad aparecen en la pestaña del creativo, una por calidad.

---

## Ideas para cultivo, secado y preparación

Lo que hay ahora funciona pero es corto: plantas, esperas, secas, lías. Estas
ideas van dirigidas a que cada fase tenga una decisión propia.

### Cultivo

- **Semillas con calidad** — ver arriba. Sin esto lo demás cojea.
- **Plantas macho y hembra.** Las hembras dan cogollos; los machos dan semillas y
  polinizan a las vecinas bajándoles la calidad. Decides si arrancarlos o dejar
  uno para tener semillas. Es una propiedad de bloque más y cambia por completo
  cómo se distribuye un cultivo.
- **Fotoperiodo.** La planta necesita horas de oscuridad para florecer: si la
  lámpara está siempre encendida crece pero no madura. Se apaga con redstone, así
  que aparece la "sala de floración" y la redstone entra en el mod.
- **Sustrato.** Plantar sobre tierra abonada con el compost que ahora produces da
  bonus de velocidad o de calidad. Cierra el círculo con la compostera.
- **Rasgos heredables** (rendimiento, velocidad, resistencia) que se mezclan al
  cruzar, tipo cría de animales. Es lo más ambicioso de esta lista.

### Secado — hecho

- [x] El sitio importa (sol rápido y arriesgado / sombra lento y seguro)
- [x] Sobresecado
- [x] Curado en barril
- **Capacidad**: que el rack acepte varias unidades a la vez en vez de una. Es lo
  único que queda de esta sección.

### Preparación — hecho

- [x] Mesa de liar, con mezcla de calidades
- [x] Mantequilla de cannabis en el caldero, con dos comidas
- [x] Filtros en la mano secundaria
- **Prensa de resina.** Mucha seca → poco concentrado, muy potente y muy caro.
  Salida para los excedentes de las partidas largas.

---

## Otras ideas

### Fáciles

**Más calidades.** Añade una constante a `content/CannabisTier.java` y ya se
registran solos las hojas, la seca, el porro y el brownie, con sus modelos,
recetas y loot. Solo hay que dibujar las texturas: si son un recoloreado, se
añaden a `scripts/gen_textures.py` con su tono en `TIER_HUE`.

**Semillas con calidad.** Ahora la calidad se cultiva desde cero cada vez. Guardar
la calidad en la semilla (con un componente de item) permitiría conservar una línea
genética buena entre partidas.

**Bancal / maceta.** Un bloque que garantice humedad y evite tener que regar.

**Comando de administración.** `/highcraft tolerance <jugador> [valor]` para ver y
ajustar la tolerancia. `ToleranceData.setTolerance` ya existe para esto. El registro
de comandos es `CommandRegistrationCallback` en Fabric y `RegisterCommandsEvent` en
NeoForge, y el cuerpo del comando puede ir en `common`.

### Medias

**Extractor / prensa de resina.** Un segundo `BlockEntity` que convierta marihuana
seca en un concentrado con efecto más corto pero mucho más intenso. La lámpara ya
deja el camino hecho para bloques con entidad.

**Plagas.** Una planta descuidada puede enfermar y bajar de calidad, lo que da
sentido a visitar el cultivo. Encaja en el `randomTick` que ya tiene
`CannabisCropBlock`.

**Efectos por combinación.** Fumar y comer a la vez, o mezclar calidades, con
resultados distintos. `CannabisEffects.applyHigh` es el único punto que habría que
tocar.

**Avances propios.** Un árbol de avances (`data/highcraft/advancement`) que guíe:
primera cosecha, primer porro, primera planta legendaria, primer trueque.

### Ambiciosas

**Dimensión / bioma "viaje mental"** al que se entra estando muy colocado.

**Compatibilidad con otros mods**: JEI/EMI para las recetas, Jade para ver el
progreso del secadero.

---

## Deuda técnica pendiente

- **`ItemProperties` está deprecado en NeoForge 21.1.** Funciona, pero en 1.21.4+
  el sistema de modelos de item cambia entero y habrá que rehacer el modelo "en
  uso" del porro.
- **Cobertura de tests limitada** a lógica pura (calidades, tolerancia, config). El
  cruce de plantas y el secado no están cubiertos porque necesitarían un mundo de
  mentira.
- **El aldeano no tiene sonido de trabajo propio**: usa el del granjero.
- **EMI está compilado pero no probado en el juego.** JEI sí, con su categoría
  visible y funcionando. Los dos a la vez se pisan, así que el entorno de pruebas
  (`installTestMods`) carga JEI; para probar EMI, cambia esa línea en
  `neoforge/build.gradle`.
- **La mesa de liar enseña que hay papel y hierba, pero no cuánto.** Son dos
  booleanos en el blockstate; las cantidades exactas solo salen en Jade. Para
  verlas en el bloque haría falta un `BlockEntityRenderer`, y su registro sí
  difiere entre loaders.
- **`scripts/` requiere Python con Pillow.** Si prefieres no depender de eso, las
  texturas y modelos que generan se pueden congelar tal cual y borrar los scripts;
  ya están todos en `common/src/main/resources`.
