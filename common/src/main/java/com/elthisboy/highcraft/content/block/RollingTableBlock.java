package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import com.elthisboy.highcraft.content.CannabisTier;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mesa de liar: el sitio propio de la fase de preparacion, que hasta ahora no
 * tenia ninguno.
 *
 * <p>Frente a la mesa de crafteo normal ofrece dos cosas:
 * <ul>
 *   <li>Rinde mas porros por unidad de marihuana seca.</li>
 *   <li>Deja <b>mezclar calidades</b>: si cargas seca de varias, el resultado sale
 *       de la media, asi que puedes estirar la buena con la mala.</li>
 * </ul>
 *
 * <p>Se usa a clics, como el resto del mod: papel, seca, y clic con la mano vacia
 * para liar.
 */
public class RollingTableBlock extends BaseEntityBlock {

    public static final MapCodec<RollingTableBlock> CODEC = simpleCodec(RollingTableBlock::new);

    /** Para que se vea encima de la mesa lo que lleva cargado. */
    public static final BooleanProperty HAS_PAPER = BooleanProperty.create("has_paper");
    public static final BooleanProperty HAS_HERB = BooleanProperty.create("has_herb");

    /**
     * Calidad media de la hierba que hay puesta, para pintarla del color que toca.
     * El rango sale del enum: con un numero fijo, anhadir una calidad crasheaba.
     */
    public static final IntegerProperty HERB_TIER =
            IntegerProperty.create("herb_tier", 0, CannabisTier.values().length - 1);

    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D);

    public RollingTableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(HAS_PAPER, false)
                .setValue(HAS_HERB, false)
                .setValue(HERB_TIER, 0));
    }

    @Override
    public MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_PAPER, HAS_HERB, HERB_TIER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RollingTableBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RollingTableBlockEntity table)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!table.canAccept(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            table.insert(stack, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RollingTableBlockEntity table)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            // Agachado se recupera lo cargado; de pie, se lia.
            if (player.isSecondaryUseActive()) {
                table.retrieve(player);
            } else {
                table.roll(player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RollingTableBlockEntity table) {
            table.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
