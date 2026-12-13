package com.elthisboy.highcraft.content.block;

import net.minecraft.world.ItemInteractionResult;
import com.elthisboy.highcraft.content.blockentity.DryingRackBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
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
 *   <li>Clic derecho con hojas (de cualquier calidad) para colgarlas en un
 *       tendedero libre; con la mano vacia se abre su ventana.</li>
 *   <li>Cada tendedero va avanzando solo con los random ticks hasta
 *       {@link #READY_STAGE}, y el producto baja a la fila de abajo.</li>
 *   <li>Las tolvas cargan hojas por arriba y sacan el producto por abajo.</li>
 * </ol>
 *
 * <p>El contenido vive en {@link DryingRackBlockEntity}; las propiedades del bloque
 * solo dicen que dibujar (hojas verdes, secas o nada, y de que calidad).
 *
 * <p>Alternativa al horno: mas lento, pero no gasta combustible.
 */
public class DryingRackBlock extends Block implements EntityBlock {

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

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DryingRackBlockEntity(pos, state);
    }

    // ── Cargar hojas / abrir la ventana ──────────────────────────────────────

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (ModItems.tierOfLeaves(stack) == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            DryingRackBlockEntity rack = DryingRackBlockEntity.get(level, pos);
            int moved = rack == null ? 0 : rack.insert(stack);
            if (moved == 0) {
                // Todo lleno: que vea por que.
                if (rack != null) {
                    player.openMenu(rack);
                }
                return ItemInteractionResult.SUCCESS;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(moved);
            }
            level.playSound(null, pos, com.elthisboy.highcraft.registry.ModSounds.RACK_HANG.get(),
                    SoundSource.BLOCKS, 0.7F, 0.95F + level.getRandom().nextFloat() * 0.1F);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            DryingRackBlockEntity rack = DryingRackBlockEntity.get(level, pos);
            if (rack != null) {
                player.openMenu(rack);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // ── Avance del secado ────────────────────────────────────────────────────

    /**
     * Avance del secado. Las reglas estan en {@link DryingRackBlockEntity#dryTick}:
     * al sol seca deprisa pero puede estropear una calidad; a la sombra va despacio y
     * la conserva; y lo seco que no se recoge se va pasando.
     */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        DryingRackBlockEntity rack = DryingRackBlockEntity.get(level, pos);
        if (rack != null) {
            rack.dryTick(level, random);
        }
    }

    /** Comparador: cuanto producto hay listo abajo. */
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack
                ? AbstractContainerMenu.getRedstoneSignalFromContainer(rack) : 0;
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
