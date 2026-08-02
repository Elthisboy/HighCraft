# Changelog

## 2.0.0 — Multiloader rewrite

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
