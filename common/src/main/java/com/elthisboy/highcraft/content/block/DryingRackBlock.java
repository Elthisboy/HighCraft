package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Secadero: convierte hojas en marihuana seca con el paso del tiempo.
 *
 * <p>Uso:
 * <ol>
 *   <li>Clic derecho con hojas (de cualquier calidad) para cargarlo.</li>
 *   <li>Va avanzando solo con los random ticks hasta {@link #READY_STAGE}.</li>
 *   <li>Clic derecho con la mano vacia para recoger el producto; si aun no esta
 *       listo, muestra el progreso en la barra de accion.</li>
 * </ol>
 *
 * <p>Alternativa al horno: mas lento, pero no gasta combustible.
 */
public class DryingRackBlock extends Block {

    public static final MapCodec<DryingRackBlock> CODEC = simpleCodec(DryingRackBlock::new);

    /** 0 = vacio, 1..3 = secando, 4 = listo. */
    public static final IntegerProperty DRYING_STAGE = IntegerProperty.create("drying_stage", 0, 4);

    /**
     * 0 = nada; 1..n = calidad de la hoja cargada (ordinal de {@link CannabisTier} + 1).
     *
     * <p>El maximo sale del propio enum: cuando se anhadio la calidad legendary
     * este rango se quedo en 3 y meter hojas legendary crasheaba el servidor con
     * "Cannot set property leaf_type to 4".
     */
    public static final IntegerProperty LEAF_TYPE =
            IntegerProperty.create("leaf_type", 0, CannabisTier.values().length);

    public static final int READY_STAGE = 4;

    /**
     * Forma real del secadero: el tablero y las cuatro patas.
     *
     * <p>Sin esto el bloque seria un cubo macizo de 16x16x16 para el juego, por
     * mucho que el modelo sea una celosia: bloquearia la luz del cielo, se
     * quedaria en sombra y oscureceria lo que tiene debajo. Al no ser una forma
     * de bloque completo, {@code propagatesSkylightDown} pasa a true y la luz lo
     * atraviesa.
     */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0.0D, 6.0D, 0.0D, 16.0D, 9.0D, 16.0D),
            Block.box(1.5D, 0.0D, 1.5D, 3.5D, 6.0D, 3.5D),
            Block.box(12.5D, 0.0D, 1.5D, 14.5D, 6.0D, 3.5D),
            Block.box(1.5D, 0.0D, 12.5D, 3.5D, 6.0D, 14.5D),
            Block.box(12.5D, 0.0D, 12.5D, 14.5D, 6.0D, 14.5D));

    public DryingRackBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(DRYING_STAGE, 0)
                .setValue(LEAF_TYPE, 0));
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DRYING_STAGE, LEAF_TYPE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** La luz del sol atraviesa los huecos entre los listones. */
    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    // ── Cargar el secadero con hojas ─────────────────────────────────────────

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(DRYING_STAGE) != 0) {
            // Ya hay algo dentro: que se encargue useWithoutItem (recoger / ver progreso).
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        CannabisTier tier = ModItems.tierOfLeaves(stack);
        if (tier == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state
                    .setValue(DRYING_STAGE, 1)
                    .setValue(LEAF_TYPE, tier.ordinal() + 1));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    // ── Recoger el producto / consultar el progreso ──────────────────────────

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        int stage = state.getValue(DRYING_STAGE);
        if (stage == 0) {
            return InteractionResult.PASS;
        }

        if (stage < READY_STAGE) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(
                        "block.highcraft.drying_rack.drying", stage, READY_STAGE), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            CannabisTier tier = tierOf(state);
            Block.popResource(level, pos, new ItemStack(ModItems.dried(tier)));
            level.setBlockAndUpdate(pos, state.setValue(DRYING_STAGE, 0).setValue(LEAF_TYPE, 0));
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // ── Avance del secado ────────────────────────────────────────────────────

    /**
     * Avance del secado y sobresecado.
     *
     * <p>Donde pongas el secadero importa:
     * <ul>
     *   <li><b>Al sol</b> seca deprisa, pero cada avance puede estropear una
     *       calidad. Bueno para sacar producto rapido, malo para el bueno.</li>
     *   <li><b>A la sombra</b> avanza mas despacio y conserva la calidad.</li>
     * </ul>
     *
     * <p>Y una vez seco no puedes olvidarte: si no lo recoges se pasa y va
     * perdiendo calidad, aunque nunca baja de la normal.
     */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(DRYING_STAGE);
        if (stage <= 0) {
            return;
        }

        HighCraftConfig config = HighCraftConfig.get();

        if (stage >= READY_STAGE) {
            overdry(state, level, pos, random, config);
            return;
        }

        boolean sunny = config.sunlightAffectsDrying && isInSun(level, pos);
        if (!sunny && random.nextDouble() >= config.shadeDryingChance) {
            return;
        }

        BlockState next = state.setValue(DRYING_STAGE, stage + 1);
        if (sunny && random.nextDouble() < config.sunDegradeChance) {
            next = degradeQuality(next);
        }

        level.setBlockAndUpdate(pos, next);
        if (stage + 1 == READY_STAGE) {
            level.playSound(null, pos, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 0.5F, 1.3F);
        }
    }

    /** Ya seco y sin recoger: se va pasando. */
    private static void overdry(BlockState state, ServerLevel level, BlockPos pos,
                                RandomSource random, HighCraftConfig config) {
        if (random.nextDouble() >= config.overdryChance) {
            return;
        }
        BlockState degraded = degradeQuality(state);
        if (degraded != state) {
            level.setBlockAndUpdate(pos, degraded);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 0.8F);
        }
    }

    /** Baja una calidad, sin pasar nunca por debajo de la normal. */
    private static BlockState degradeQuality(BlockState state) {
        int leafType = state.getValue(LEAF_TYPE);
        return leafType > 1 ? state.setValue(LEAF_TYPE, leafType - 1) : state;
    }

    /** Le da el sol de lleno: cielo despejado encima, de dia y sin lluvia. */
    public static boolean isInSun(Level level, BlockPos pos) {
        return level.canSeeSky(pos.above()) && level.isDay() && !level.isRaining();
    }

    /** Tickea tambien cuando ya esta listo, para poder pasarse. */
    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(DRYING_STAGE) > 0;
    }

    /** Calidad de lo que hay secandose ahora mismo. */
    public static CannabisTier tierOf(BlockState state) {
        int leafType = state.getValue(LEAF_TYPE);
        if (leafType <= 0 || leafType > CannabisTier.values().length) {
            return CannabisTier.NORMAL;
        }
        return CannabisTier.values()[leafType - 1];
    }
}
