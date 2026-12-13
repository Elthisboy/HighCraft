# Changelog

## 2.1.0 — Genetics, new stations and more Minecraft versions

HighCraft now runs on **Minecraft 1.21.1, 1.21.11 and 26.1–26.4**, on both
Fabric and NeoForge. Your 2.0.x worlds load as they are: old seeds, racks and
tolerance carry over.

### Growing

- **Plant genetics.** Seeds carry vigor, yield and potency, and each plant is
  male or female. Flowering males pollinate females within 6 blocks, and the
  seeds they drop mix both parents' traits, with small mutations.
- **Strains: Indica, Sativa and Hybrid.** Indica grows 25% faster. Sativa
  grows 20% slower but drops one more leaf. Crossing Indica with Sativa gives
  Hybrid. Plain seeds roll a random strain when planted.
- **Grow lamp cycles.** The lamp runs a growth cycle by default and a bloom
  cycle when powered by redstone. Covered plants under a growth lamp stay
  vegetative and may gain yield.
- **Rich Soil**: crops grow on it faster than on wet farmland.
- **Hydroponic tray**: fill it with a water bucket and it feeds the crop even
  better than rich soil. The water is not used up.

### Processing

- **The drying rack has a window.** It has four racks of up to 16 leaves each,
  with the same sun and shade rules as before. Hoppers can load and empty it,
  and comparators read it.
- **Vaporizer**: load a dried bud and take three puffs. It gives a softer high
  than the bong and affects only you.
- **Cannabis tea**, one per quality, brewed from bottles, water and a dried
  bud. Drink it like a potion.
- **Daily market prices.** Each quality tier has a price that changes every
  day, and the Cannabis Trader charges more for the tiers you have been
  selling.

### Balance

- Tolerance now shortens a high by 6% per point instead of a flat amount.
  Bong hits add 2 points, and tolerance drops one point every half day.
- Side effects are gentler: no poison on every hit, and Jump Boost is capped
  at level II.
- Leaf drops are back near the old 1–3 per plant.

### Looks and sound

- New models and textures for the bong, grow lamp, drying rack and rolling
  table, and a redrawn blunt.
- Seven new sounds: pollination, the lamp switch, the drying rack, the
  lighter, the start of the high and the comedown. The original recordings
  are kept.

### Other mods (all optional)

- **REI**, **WTHIT** and **The One Probe** show the same information as JEI
  and Jade.
- **CC: Tweaked** computers can read the drying rack, curing barrel and grow
  lamp.
- **Farmer's Delight**: cook cannabis butter and brownies in the cooking pot.
- **Create** (1.21.1, NeoForge): a heated mixer makes cannabis butter and a mixer
  makes brownies.
- **Patchouli** (1.21.1): a guide book covering growing, processing and
  consuming. Craft it from a book and a cannabis seed.
- A **settings screen**, opened from Mod Menu on Fabric and from the mod list
  on NeoForge.
- Common `c:` tags for seeds, crops and foods.

Which of these mods exist depends on your Minecraft version; HighCraft uses
whichever ones you have installed.

## 2.0.2 — Update notifications

Nothing changes in the game itself. If you are already on 2.0.1 there is no
hurry — this only adds the plumbing that tells you about future releases.

- **The mod now checks for new versions** and says so in the NeoForge mod list,
  so you are not left on an old build without knowing.
- **Added an issue tracker link** to both loaders, so reporting a bug is one
  click from the mod list instead of a search.

## 2.0.1 — Crossbreeding actually works

> **2.0.0 was never published.** This is the first public 2.x release, so
> everything listed under 2.0.0 below is new to you as well — the multiloader
> rewrite, the quality system, drying and curing, the rolling table, butter,
> filter tips, the trader villager, the advancements and the Jade/JEI/EMI
> support. Read both sections.

### Growing

- **Crossbreeding was effectively broken.** It rolled a 12% chance on every
  random tick, and a given block only gets a random tick about once a minute, so
  a single quality step took around ten minutes of pure luck with nothing to
  show for it. Plants now schedule their own upgrade attempt at a set, slightly
  randomised time — one minute to reach Premium, two for Primo, three for
  Legendary. It is saved with the world and no longer depends on
  `randomTickSpeed`.
- **Primo and Legendary now require an indoor grow**: no open sky above the
  plant, and a grow lamp within range. Normal → Premium still works in an
  ordinary outdoor field. A plant that does not qualify keeps trying, so you can
  build the room later without replanting.
- **Plants get visibly taller with quality** — Normal one block, Legendary
  nearly two — so you can read a field at a glance.
- **Quality colouring is much subtler.** Full recolouring turned high-quality
  plants purple and orange, which stopped looking like cannabis; now it is a
  tint over the original green.
- **Upgrading now has a visible burst of particles** over the whole plant,
  bigger the higher the quality, with an extra flourish for Legendary.

### Grow Lamp

- **Rebuilt as a real UV grow panel**: a custom hanging model with a heat sink,
  a recessed board of 49 diodes, and a magenta haze drifting down onto the
  crops. It shows the 3D model in the inventory.
- Note that Minecraft has no coloured block light, so the light it casts is
  still white. The haze is the closest a mod can get without shaders.

### Fixes

- **Mature plants changed silhouette on ripening.** Growth stages used the
  cross model while the ripe stage used the four-plane wheat model.
- Jade now says *why* a plant has stopped improving, instead of only saying it
  can improve.
- JEI and EMI have a crossbreeding entry. It was the one mechanic that happens
  on its own, with nothing to click, and so the easiest to never discover.
- The bundled `LICENSE` file said CC0 while the mod metadata declared
  CC BY-NC-SA 4.0. The licence is **CC BY-NC-SA 4.0**.

### Config

- `crossbreedChance` is gone, replaced by **`crossbreedDelayTicks`** (default
  `1200`, one minute). Old config files keep working; the stale key is ignored.

## 2.0.0 — Multiloader rewrite (never published)

**HighCraft now runs on both Fabric and NeoForge** for Minecraft 1.21.1, from a
single shared codebase. One jar per loader, no extra libraries to install.

### Growing

- **Plant quality is now a real system.** A mature plant next to another mature
  plant of equal or better quality can improve over time, so you work your way up
  Normal → Premium → Primo → **Legendary** instead of relying on luck.
- **Seeds inherit their plant's quality**, so a good genetic line is yours to
  keep. Harvest a plant early and you only get a plain seed back.
- **Grow Lamp**: speeds up nearby crops and emits light, so you can farm
  underground. Works on vanilla crops too.

### Drying and curing

- **Where you put the drying rack matters.** In direct sunlight it dries fast but
  each step risks losing quality; in the shade it is slower and preserves it.
- **Over-drying**: leave it unattended once it is done and it degrades.
- **Curing Barrel**: rest dried marijuana for a day and it comes out one quality
  better. Caps at Primo — Legendary only comes from crossbreeding.

### Preparing

- **Rolling Table**: 3 joints per unit instead of 2, and you can **mix qualities**
  for an average result. Shows the loaded paper and herb on the table.
- **Cannabis Butter**: cook dried marijuana in a water cauldron placed over fire,
  then bake it into brownies and cookies.
- **Filter Tips**: hold one in your off hand while smoking for a shorter but much
  gentler high.
- **The wood pipe is now loaded explicitly** and shows what quality it holds.

### Effects

- **Comedown** when the high wears off, and extra penalties once your tolerance
  gets high.
- **Screen tint** while high, greener and stronger the purer the strain.
- Tolerance is shown in the action bar as you consume.

### Quality of life

- **Cannabis Trader villager** with a five-level trade list, working at a drying
  rack.
- **8 advancements** guiding you from first seed to a legendary strain.
- **Jade, JEI and EMI support** (all optional): block state at a glance, and a
  recipe category explaining every process that is not a vanilla recipe.
- Cannabis is compostable.
- Configurable in `config/highcraft.json`.
- Spanish (Spain) and Latin American Spanish are now distinct translations.

### Fixes

- **Tolerance never worked.** It was written to a throwaway NBT tag, so it always
  read 0 and the high always lasted the same.
- **Edibles used a real-time background thread**, which ignored game pause and
  could fire after leaving the world.
- **Bong smoke particles were invisible to everyone**, and the bong ignored the
  quality you loaded it with.
- **The drying rack and bong blocked skylight** as if they were solid cubes.
- **15 of 28 textures were 1×1 pixel placeholders** — the blunt, bong, pipe,
  drying rack, brownies and every premium and primo variant. All redrawn.
- The `High` effect had no icon and showed the missing-texture placeholder.
- Finished products now stack to 16 instead of 64.
