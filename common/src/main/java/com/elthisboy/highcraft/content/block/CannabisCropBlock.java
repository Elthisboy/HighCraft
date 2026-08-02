package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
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

    public static final MapCodec<CannabisCropBlock> CODEC = simpleCodec(CannabisCropBlock::new);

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

    @Override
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
        if (level.getRawBrightness(pos, 0) >= 9) {
            int age = this.getAge(state);
            if (age < this.getMaxAge()) {
                float speed = growthSpeed(this, level, pos);
                if (random.nextInt((int) (25.0F / speed) + 1) == 0) {
                    level.setBlock(pos, state.setValue(this.getAgeProperty(), age + 1), Block.UPDATE_CLIENTS);
                    return;
                }
            }
        }
        tryCrossbreed(level.getBlockState(pos), level, pos, random);
    }

    /**
     * Igual que vanilla pero conservando la calidad: el original reconstruye el
     * estado con {@code getStateForAge}, que la perderia. Lo usa tanto el polvo de
     * hueso como la lampara de cultivo.
     */
    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(this.getAge(state) + this.getBonemealAgeIncrease(level), this.getMaxAge());
        level.setBlock(pos, state.setValue(this.getAgeProperty(), age), Block.UPDATE_CLIENTS);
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
                    bonus = soil.getValue(FarmBlock.MOISTURE) > 0 ? 3.0F : 1.0F;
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
     * Una planta madura sube de calidad si tiene al lado otra planta madura de
     * calidad igual o mejor. La probabilidad baja segun sube la calidad, para que
     * llegar a legendary cueste.
     */
    private static void tryCrossbreed(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(state.getBlock() instanceof CannabisCropBlock crop) || !crop.isMaxAge(state)) {
            return;
        }
        int quality = state.getValue(QUALITY);
        if (quality >= MAX_QUALITY) {
            return;
        }

        double chance = HighCraftConfig.get().crossbreedChance / (quality + 1);
        if (random.nextDouble() >= chance) {
            return;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbourPos = pos.relative(direction);
            BlockState neighbour = level.getBlockState(neighbourPos);
            if (neighbour.getBlock() instanceof CannabisCropBlock neighbourCrop
                    && neighbourCrop.isMaxAge(neighbour)
                    && neighbour.getValue(QUALITY) >= quality) {
                level.setBlockAndUpdate(pos, state.setValue(QUALITY, quality + 1));
                level.levelEvent(LevelEvents.BONEMEAL_PARTICLES, pos, 0);
                return;
            }
        }
    }

    /** Calidad de una planta concreta. */
    public static CannabisTier tierOf(BlockState state) {
        return CannabisTier.byIndex(state.getValue(QUALITY));
    }

    private static final class LevelEvents {
        /** Las particulas verdes del polvo de hueso. */
        private static final int BONEMEAL_PARTICLES = 2005;
    }
}
