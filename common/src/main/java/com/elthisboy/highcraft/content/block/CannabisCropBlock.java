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

/**
 * Cultivo de cannabis.
 *
 * <p>Aparte de la edad normal de un cultivo, guarda una <b>calidad</b>: una planta
 * madura rodeada de otras plantas maduras de calidad igual o mejor puede subir de
 * calidad con el tiempo. Asi las calidades altas se cultivan en vez de depender
 * solo de la suerte al cosechar, y hay una progresion real
 * normal -> premium -> primo -> legendary.
 *
 * <p>El crecimiento esta reimplementado en vez de heredado porque
 * {@link CropBlock#getStateForAge(int)} construye el estado desde cero y perderia
 * la calidad en cada tick de crecimiento.
 */
public class CannabisCropBlock extends CropBlock {

    public static final MapCodec<CannabisCropBlock> CODEC = Mc.blockCodec(CannabisCropBlock::new);

    /** Calidad de la planta: el ordinal de {@link CannabisTier}. */
    public static final IntegerProperty QUALITY =
            IntegerProperty.create("quality", 0, CannabisTier.values().length - 1);

    private static final int MAX_QUALITY = CannabisTier.values().length - 1;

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
                .setValue(QUALITY, 0));
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(QUALITY);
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
            return;
        }
        if (level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        float speed = growthSpeed(this, level, pos);
        if (random.nextInt((int) (25.0F / speed) + 1) != 0) {
            return;
        }

        BlockState grown = state.setValue(this.getAgeProperty(), age + 1);
        level.setBlock(pos, grown, Block.UPDATE_CLIENTS);
        scheduleCrossbreed(grown, level, pos, random);
    }

    /**
     * Igual que vanilla pero conservando la calidad: el original reconstruye el
     * estado con {@code getStateForAge}, que la perderia. Lo usa tanto el polvo de
     * hueso como la lampara de cultivo.
     */
    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(this.getAge(state) + this.getBonemealAgeIncrease(level), this.getMaxAge());
        BlockState grown = state.setValue(this.getAgeProperty(), age);
        level.setBlock(pos, grown, Block.UPDATE_CLIENTS);
        if (level instanceof ServerLevel server) {
            scheduleCrossbreed(grown, server, pos, level.getRandom());
        }
    }

    /** Una planta puesta ya madura (con un comando, o al cargar el mundo) tambien cuenta. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState,
                           boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            scheduleCrossbreed(state, server, pos, level.getRandom());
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
    private static float growthSpeed(Block crop, BlockGetter level, BlockPos pos) {
        float speed = 1.0F;
        BlockPos below = pos.below();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                float bonus = 0.0F;
                BlockState soil = level.getBlockState(below.offset(dx, 0, dz));
                if (soil.is(Blocks.FARMLAND)) {
                    bonus = soil.getValue(FarmlandBlock.MOISTURE) > 0 ? 3.0F : 1.0F;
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
        int base = HighCraftConfig.get().crossbreedDelayTicks * (quality + 1);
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

    /** Calidad de una planta concreta. */
    public static CannabisTier tierOf(BlockState state) {
        return CannabisTier.byIndex(state.getValue(QUALITY));
    }
}
