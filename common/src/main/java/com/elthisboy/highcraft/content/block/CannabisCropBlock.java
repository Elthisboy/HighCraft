package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.Heightmap;
import com.elthisboy.highcraft.content.genetics.Genetics;
import com.elthisboy.highcraft.content.genetics.PlantSex;
import com.elthisboy.highcraft.content.item.CannabisSeedItem;
import com.elthisboy.highcraft.registry.ModSounds;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Cultivo de cannabis.
 *
 * <p>Aparte de la edad normal de un cultivo, guarda una <b>calidad</b>: una planta
 * madura rodeada de otras plantas maduras de calidad igual o mejor puede subir de
 * calidad con el tiempo. Asi las calidades altas se cultivan en vez de depender
 * solo de la suerte al cosechar, y hay una progresion real
 * normal -> premium -> primo -> legendary.
 *
 * <p>Ademas lleva su genetica: sexo ({@link PlantSex}) y tres rasgos heredables
 * ({@link Genetics}). Los machos, al florecer, polinizan a las hembras de alrededor;
 * una hembra polinizada da muchas semillas que mezclan los rasgos de los dos.
 *
 * <p>Fotoperiodo: bajo techo, con una lampara de cultivo en ciclo de crecimiento
 * (sin redstone) la planta se queda en la ultima etapa vegetativa y no florece. Con
 * la lampara en ciclo de floracion (con redstone) florece. Mientras espera, la
 * lampara le puede subir el rendimiento.
 *
 * <p>El crecimiento esta reimplementado en vez de heredado porque
 * {@link CropBlock#getStateForAge(int)} construye el estado desde cero y perderia
 * la calidad y la genetica en cada tick de crecimiento.
 */
public class CannabisCropBlock extends CropBlock {

    public static final MapCodec<CannabisCropBlock> CODEC = Mc.blockCodec(CannabisCropBlock::new);

    /** Calidad de la planta: el ordinal de {@link CannabisTier}. */
    public static final IntegerProperty QUALITY =
            IntegerProperty.create("quality", 0, CannabisTier.values().length - 1);

    private static final int MAX_QUALITY = CannabisTier.values().length - 1;

    /** Sexo, y si una hembra ya tiene polen. */
    public static final EnumProperty<PlantSex> SEX = EnumProperty.create("sex", PlantSex.class);
    public static final IntegerProperty VIGOR = IntegerProperty.create("vigor", Genetics.MIN, Genetics.MAX);
    public static final IntegerProperty YIELD = IntegerProperty.create("yield", Genetics.MIN, Genetics.MAX);
    public static final IntegerProperty POTENCY = IntegerProperty.create("potency", Genetics.MIN, Genetics.MAX);
    public static final EnumProperty<com.elthisboy.highcraft.content.genetics.Strain> STRAIN =
            EnumProperty.create("strain", com.elthisboy.highcraft.content.genetics.Strain.class);

    /** Primera etapa de floracion: desde aqui se ve el sexo y los machos sueltan polen. */
    public static final int FLOWER_AGE = 5;

    /** Alcance del polen de un macho, en bloques (en horizontal; en vertical, uno). */
    public static final int POLLEN_RADIUS = 6;

    /** Probabilidad de que una hembra sin polen suelte una semilla (autopolinizada). */
    private static final float SELFED_SEED_CHANCE = 0.3F;

    /** Probabilidad por pulso de la lampara de que una planta en espera gane rendimiento. */
    private static final float VEG_BOOST_CHANCE = 0.25F;

    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 3.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 5.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 6.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 7.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 9.0D, 16.0D),
    };

    public CannabisCropBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(this.getAgeProperty(), 0)
                .setValue(QUALITY, 0)
                .setValue(SEX, PlantSex.FEMALE)
                .setValue(VIGOR, Genetics.DEFAULT.vigor())
                .setValue(YIELD, Genetics.DEFAULT.yield())
                .setValue(POTENCY, Genetics.DEFAULT.potency())
                .setValue(STRAIN, Genetics.DEFAULT.strain()));
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(QUALITY, SEX, VIGOR, YIELD, POTENCY, STRAIN);
    }

    /** Ademas de la tierra de cultivo, el sustrato abonado y la bandeja hidroponica. */
    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND) || state.is(ModBlocks.RICH_SOIL.get())
                || state.is(ModBlocks.HYDROPONIC_TRAY.get());
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.CANNABIS_SEED.get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[this.getAge(state)];
    }

    // ── Crecimiento (conservando la calidad) ─────────────────────────────────

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = this.getAge(state);
        if (age >= this.getMaxAge()) {
            // Red de seguridad: plantas que ya estaban maduras antes de que existiera
            // el tick programado (mundos viejos, /setblock) se apuntan aqui.
            scheduleCrossbreed(state, level, pos, random);
            // Un macho maduro sigue soltando polen: llega a las hembras que florecen despues.
            pollinate(state, level, pos);
            return;
        }
        if (level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        if (age == FLOWER_AGE - 1 && !canFlower(level, pos)) {
            return;
        }
        float speed = growthSpeed(this, level, pos) * geneticsOf(state).growthMultiplier();
        if (random.nextInt((int) (25.0F / speed) + 1) != 0) {
            return;
        }

        BlockState grown = state.setValue(this.getAgeProperty(), age + 1);
        level.setBlock(pos, grown, Block.UPDATE_CLIENTS);
        scheduleCrossbreed(grown, level, pos, random);
        pollinate(grown, level, pos);
    }

    /**
     * Igual que vanilla pero conservando la calidad: el original reconstruye el
     * estado con {@code getStateForAge}, que la perderia. Lo usa tanto el polvo de
     * hueso como la lampara de cultivo.
     */
    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int current = this.getAge(state);
        int age = Math.min(current + this.getBonemealAgeIncrease(level), this.getMaxAge());
        // El fotoperiodo manda tambien sobre el polvo de hueso y la lampara.
        if (current < FLOWER_AGE && age >= FLOWER_AGE && !canFlower(level, pos)) {
            age = FLOWER_AGE - 1;
        }
        if (age == current) {
            return;
        }
        BlockState grown = state.setValue(this.getAgeProperty(), age);
        level.setBlock(pos, grown, Block.UPDATE_CLIENTS);
        if (level instanceof ServerLevel server) {
            scheduleCrossbreed(grown, server, pos, level.getRandom());
            pollinate(grown, server, pos);
        }
    }

    /** Una planta puesta ya madura (con un comando, o al cargar el mundo) tambien cuenta. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState,
                           boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            scheduleCrossbreed(state, server, pos, level.getRandom());
            pollinate(state, server, pos);
        }
    }

    /**
     * Velocidad de crecimiento segun la tierra de debajo y las plantas vecinas.
     *
     * <p>Es el mismo calculo que {@code CropBlock.getGrowthSpeed}, reimplementado
     * porque NeoForge parchea esa funcion y le cambia el primer parametro de
     * {@code Block} a {@code BlockState}: llamarla directamente compila en un
     * loader y falla en el otro.
     */
    /** Lo que aporta el sustrato abonado (la tierra de cultivo mojada aporta 3). */
    private static final float RICH_SOIL_BONUS = 4.5F;

    /** La bandeja con agua es lo que mas alimenta; vacia, como tierra seca. */
    private static final float HYDROPONIC_BONUS = 6.0F;

    private static float growthSpeed(Block crop, BlockGetter level, BlockPos pos) {
        float speed = 1.0F;
        BlockPos below = pos.below();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                float bonus = 0.0F;
                BlockState soil = level.getBlockState(below.offset(dx, 0, dz));
                if (soil.is(Blocks.FARMLAND)) {
                    bonus = soil.getValue(FarmlandBlock.MOISTURE) > 0 ? 3.0F : 1.0F;
                } else if (soil.is(ModBlocks.RICH_SOIL.get())) {
                    // El sustrato abonado no se seca y alimenta mas que la tierra mojada.
                    bonus = RICH_SOIL_BONUS;
                } else if (soil.is(ModBlocks.HYDROPONIC_TRAY.get())) {
                    bonus = soil.getValue(com.elthisboy.highcraft.content.block.HydroponicTrayBlock.FILLED)
                            ? HYDROPONIC_BONUS : 1.0F;
                }
                if (dx != 0 || dz != 0) {
                    bonus /= 4.0F;
                }
                speed += bonus;
            }
        }

        // Plantada en fila o en columna crece rapido; en bloque macizo, mas lento.
        BlockPos north = pos.north();
        BlockPos south = pos.south();
        BlockPos west = pos.west();
        BlockPos east = pos.east();
        boolean alongX = level.getBlockState(west).is(crop) || level.getBlockState(east).is(crop);
        boolean alongZ = level.getBlockState(north).is(crop) || level.getBlockState(south).is(crop);

        if (alongX && alongZ) {
            speed /= 2.0F;
        } else {
            boolean diagonal = level.getBlockState(west.north()).is(crop)
                    || level.getBlockState(east.north()).is(crop)
                    || level.getBlockState(east.south()).is(crop)
                    || level.getBlockState(west.south()).is(crop);
            if (diagonal) {
                speed /= 2.0F;
            }
        }

        return speed;
    }

    // ── Cruce ────────────────────────────────────────────────────────────────

    /**
     * Cuando una planta madura y todavia puede mejorar, se apunta un intento de
     * cruce para dentro de un rato.
     *
     * <p>Los ticks programados se guardan en el mundo y van por tiempo real, no
     * por {@code randomTickSpeed}. Eso importa: cuando esto dependia de una
     * probabilidad por random tick, un bloque concreto recibia un tick cada ~70
     * segundos con la velocidad normal, asi que el cruce era una loteria tan lenta
     * que parecia estar roto.
     */
    private static void scheduleCrossbreed(BlockState state, ServerLevel level, BlockPos pos,
                                           RandomSource random) {
        if (!(state.getBlock() instanceof CannabisCropBlock crop) || !crop.isMaxAge(state)) {
            return;
        }
        int quality = state.getValue(QUALITY);
        if (quality >= MAX_QUALITY) {
            return;
        }
        if (level.getBlockTicks().hasScheduledTick(pos, crop)) {
            return;
        }

        // Subir de calidad cuesta mas cuanto mejor es ya la planta. La mitad del
        // tiempo es al azar para que un campo entero no suba de golpe a la vez.
        int base = Math.max(2, Math.round(HighCraftConfig.get().crossbreedDelayTicks * (quality + 1)
                * geneticsOf(state).crossbreedDelayMultiplier()));
        level.scheduleTick(pos, crop, base / 2 + random.nextInt(base / 2 + 1));
    }

    /** Le toca a la planta intentar el cruce. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!tryCrossbreed(state, level, pos)) {
            // Sin vecina buena todavia, o ya subida: se vuelve a apuntar sola. Asi
            // una planta plantada sola acaba subiendo en cuanto le pongas compania.
            scheduleCrossbreed(level.getBlockState(pos), level, pos, random);
        }
    }

    /**
     * Una planta madura sube de calidad si tiene al lado otra planta madura de
     * calidad igual o mejor.
     *
     * @return si ha subido de calidad
     */
    private static boolean tryCrossbreed(BlockState state, ServerLevel level, BlockPos pos) {
        if (!(state.getBlock() instanceof CannabisCropBlock crop) || !crop.isMaxAge(state)) {
            return false;
        }
        int quality = state.getValue(QUALITY);
        if (quality >= MAX_QUALITY) {
            return false;
        }
        if (!isIndoorSetupOk(level, pos, quality + 1)) {
            return false;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState neighbour = level.getBlockState(pos.relative(direction));
            if (neighbour.getBlock() instanceof CannabisCropBlock neighbourCrop
                    && neighbourCrop.isMaxAge(neighbour)
                    && neighbour.getValue(QUALITY) >= quality) {
                level.setBlockAndUpdate(pos, state.setValue(QUALITY, quality + 1));
                celebrate(level, pos, quality + 1);
                return true;
            }
        }
        return false;
    }

    /**
     * A partir de esta calidad hace falta cultivo de interior.
     *
     * <p>Premium sale en un huerto normal al aire libre; primo y legendary no. Es
     * lo que separa "planto y espero" de montar un armario con lampara, y hace que
     * la lampara de cultivo sirva para algo mas que acelerar el crecimiento.
     */
    private static final int INDOOR_FROM_TIER = CannabisTier.PRIMO.ordinal();

    /**
     * Si la planta cumple lo que pide la calidad a la que quiere subir: bajo techo
     * y con una lampara de cultivo cerca, de primo en adelante.
     */
    public static boolean isIndoorSetupOk(Level level, BlockPos pos, int nextQuality) {
        if (nextQuality < INDOOR_FROM_TIER) {
            return true;
        }
        return !level.canSeeSky(pos) && hasGrowLampNear(level, pos);
    }

    /**
     * Busca una lampara de cultivo con el mismo alcance con el que la lampara hace
     * crecer las plantas: su radio horizontal, y de su altura hasta dos bloques por
     * debajo. Desde la planta, eso es mirar hacia arriba.
     */
    private static boolean hasGrowLampNear(Level level, BlockPos pos) {
        int radius = HighCraftConfig.get().growLampRadius;
        for (BlockPos candidate : BlockPos.betweenClosed(
                pos.offset(-radius, 0, -radius), pos.offset(radius, 2, radius))) {
            if (level.getBlockState(candidate).is(ModBlocks.GROW_LAMP.get())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Alto visible de la planta madura de cada calidad, en bloques. Cuadra con los
     * modelos que genera {@code scripts/gen_models.py}; si alli cambian las alturas,
     * aqui tambien.
     */
    private static final double[] PLANT_HEIGHT = {1.0D, 1.31D, 1.44D, 1.75D};

    /**
     * El chispazo verde de subir de calidad.
     *
     * <p>Antes esto era el evento de particulas del polvo de hueso, que suelta una
     * nube pequenha a ras del bloque: en una planta de casi dos bloques no se veia.
     * Ahora las particulas cubren la planta entera y son mas cuanto mejor es la
     * calidad, que es el momento que uno quiere pillar de reojo.
     */
    private static void celebrate(ServerLevel level, BlockPos pos, int quality) {
        double height = PLANT_HEIGHT[Math.clamp(quality, 0, PLANT_HEIGHT.length - 1)];
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5D, pos.getY() + height / 2.0D, pos.getZ() + 0.5D,
                12 + 10 * quality, 0.35D, height / 2.0D, 0.35D, 0.0D);

        if (quality >= MAX_QUALITY) {
            // Legendary es el final del cultivo: que se note desde lejos.
            level.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + height, pos.getZ() + 0.5D,
                    10, 0.2D, 0.1D, 0.2D, 0.03D);
        }
    }

    // ── Fotoperiodo ──────────────────────────────────────────────────────────

    /** Luz de las lamparas de alrededor de una planta. */
    public enum LampCycle { NONE, GROWTH, BLOOM }

    /** Que ciclo marcan las lamparas cercanas: basta una en floracion. */
    public static LampCycle lampCycle(Level level, BlockPos pos) {
        int radius = HighCraftConfig.get().growLampRadius;
        LampCycle cycle = LampCycle.NONE;
        for (BlockPos candidate : BlockPos.betweenClosed(
                pos.offset(-radius, 0, -radius), pos.offset(radius, 2, radius))) {
            BlockState lamp = level.getBlockState(candidate);
            if (lamp.is(ModBlocks.GROW_LAMP.get())) {
                if (lamp.getValue(GrowLampBlock.BLOOM)) {
                    return LampCycle.BLOOM;
                }
                cycle = LampCycle.GROWTH;
            }
        }
        return cycle;
    }

    /**
     * Si la planta puede pasar a floracion. Al aire libre manda el sol, y bajo techo
     * sin lampara no hay quien controle la luz: florece. Solo la retiene una lampara
     * en ciclo de crecimiento.
     */
    public static boolean canFlower(Level level, BlockPos pos) {
        return !isCovered(level, pos) || lampCycle(level, pos) != LampCycle.GROWTH;
    }

    /**
     * Si hay algo encima de la planta (techo, o la propia lampara). Se mira el mapa
     * de alturas y no la luz del cielo: la luz se recalcula con retraso, y una
     * lampara colgada encima ya cuenta como cultivo de interior.
     */
    public static boolean isCovered(Level level, BlockPos pos) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) > pos.getY() + 1;
    }

    /** La planta esta esperando en vegetativo por la lampara. */
    public static boolean isHeldInGrowth(Level level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof CannabisCropBlock crop
                && crop.getAge(state) == FLOWER_AGE - 1
                && !canFlower(level, pos);
    }

    /**
     * Pulso de la lampara sobre una planta en espera: a veces le sube el
     * rendimiento. Es la recompensa por alargar el vegetativo antes de florecer.
     *
     * @return si ha ganado rendimiento
     */
    public static boolean growthBoost(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        int yield = state.getValue(YIELD);
        if (yield >= Genetics.MAX || random.nextFloat() >= VEG_BOOST_CHANCE) {
            return false;
        }
        level.setBlockAndUpdate(pos, state.setValue(YIELD, yield + 1));
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.0D);
        return true;
    }

    // ── Polen y semillas ─────────────────────────────────────────────────────

    /**
     * Un macho en flor poliniza a las hembras en flor que tiene alrededor.
     *
     * @return cuantas hembras ha polinizado
     */
    public static int pollinate(BlockState state, ServerLevel level, BlockPos pos) {
        if (!(state.getBlock() instanceof CannabisCropBlock crop)
                || state.getValue(SEX) != PlantSex.MALE || crop.getAge(state) < FLOWER_AGE) {
            return 0;
        }
        int pollinated = 0;
        for (BlockPos target : BlockPos.betweenClosed(
                pos.offset(-POLLEN_RADIUS, -1, -POLLEN_RADIUS), pos.offset(POLLEN_RADIUS, 1, POLLEN_RADIUS))) {
            BlockState other = level.getBlockState(target);
            if (other.getBlock() instanceof CannabisCropBlock otherCrop
                    && other.getValue(SEX) == PlantSex.FEMALE
                    && otherCrop.getAge(other) >= FLOWER_AGE) {
                level.setBlock(target, other.setValue(SEX, PlantSex.POLLINATED), Block.UPDATE_CLIENTS);
                level.sendParticles(ParticleTypes.WHITE_ASH,
                        target.getX() + 0.5D, target.getY() + 0.8D, target.getZ() + 0.5D,
                        6, 0.3D, 0.3D, 0.3D, 0.0D);
                pollinated++;
            }
        }
        if (pollinated > 0) {
            level.playSound(null, pos, ModSounds.POLLINATE.get(), SoundSource.BLOCKS, 0.7F,
                    0.9F + level.getRandom().nextFloat() * 0.2F);
        }
        return pollinated;
    }

    /**
     * Las hojas salen de la tabla de loot (segun sexo y rendimiento); las semillas
     * se anhaden aqui porque llevan la genetica cruzada, y eso una tabla de loot no
     * lo puede calcular.
     */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, params));
        // La sativa madura suelta mas hojas que lo que dice la tabla de loot.
        int extra = state.getValue(STRAIN).extraLeaves();
        if (extra > 0 && isMaxAge(state)) {
            drops.stream().filter(stack -> stack.is(ModItems.leaves(tierOf(state)))).findFirst()
                    .ifPresent(stack -> stack.grow(extra));
        }
        Vec3 origin = params.getOptionalParameter(LootContextParams.ORIGIN);
        if (origin != null) {
            drops.addAll(seedsFor(state, params.getLevel(), BlockPos.containing(origin), params.getLevel().getRandom()));
        }
        return drops;
    }

    /** Semillas que suelta una planta al romperse. */
    public static List<ItemStack> seedsFor(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(state.getBlock() instanceof CannabisCropBlock crop)) {
            return List.of();
        }
        CannabisTier tier = tierOf(state);
        Genetics mother = geneticsOf(state);
        if (!crop.isMaxAge(state)) {
            // Cosecha en verde: una semilla corriente. Se pierde la linea genetica.
            return List.of(CannabisSeedItem.withTier(CannabisTier.NORMAL, 1));
        }
        List<ItemStack> seeds = new ArrayList<>();
        switch (state.getValue(SEX)) {
            case FEMALE -> {
                if (random.nextFloat() < SELFED_SEED_CHANCE) {
                    seeds.add(CannabisSeedItem.of(tier, Genetics.cross(mother, mother, random), 1));
                }
            }
            case POLLINATED -> {
                Genetics father = nearestMale(level, pos).orElse(mother);
                int count = 2 + random.nextInt(3);
                for (int i = 0; i < count; i++) {
                    seeds.add(CannabisSeedItem.of(tier, Genetics.cross(mother, father, random), 1));
                }
            }
            case MALE -> seeds.add(CannabisSeedItem.of(tier, Genetics.cross(mother, mother, random), 1));
        }
        return seeds;
    }

    /** Rasgos del macho en flor mas cercano, el que ha puesto el polen. */
    private static Optional<Genetics> nearestMale(Level level, BlockPos pos) {
        Genetics best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos candidate : BlockPos.betweenClosed(
                pos.offset(-POLLEN_RADIUS, -1, -POLLEN_RADIUS), pos.offset(POLLEN_RADIUS, 1, POLLEN_RADIUS))) {
            BlockState other = level.getBlockState(candidate);
            if (other.getBlock() instanceof CannabisCropBlock crop && other.getValue(SEX) == PlantSex.MALE
                    && crop.getAge(other) >= FLOWER_AGE) {
                double distance = candidate.distSqr(pos);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = geneticsOf(other);
                }
            }
        }
        return Optional.ofNullable(best);
    }

    // ── Genetica en el estado ────────────────────────────────────────────────

    public static Genetics geneticsOf(BlockState state) {
        return new Genetics(state.getValue(VIGOR), state.getValue(YIELD), state.getValue(POTENCY),
                state.getValue(STRAIN));
    }

    public static BlockState withGenetics(BlockState state, Genetics genetics) {
        return state.setValue(VIGOR, genetics.vigor())
                .setValue(YIELD, genetics.yield())
                .setValue(POTENCY, genetics.potency())
                .setValue(STRAIN, genetics.strain());
    }

    public static PlantSex sexOf(BlockState state) {
        return state.getValue(SEX);
    }

    /** Calidad de una planta concreta. */
    public static CannabisTier tierOf(BlockState state) {
        return CannabisTier.byIndex(state.getValue(QUALITY));
    }
}
