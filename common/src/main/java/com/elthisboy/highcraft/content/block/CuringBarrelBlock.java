package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Barril de curado: la segunda fase despues del secado.
 *
 * <p>Metes marihuana seca, la dejas reposar unos dias de juego y sale una calidad
 * mejor. Es lo que le da sentido al tiempo muerto entre cosechas.
 *
 * <p>A proposito <b>no</b> llega a legendary: el curado sube hasta primo como
 * mucho. La calidad maxima se gana cruzando plantas, no esperando.
 */
public class CuringBarrelBlock extends BaseEntityBlock {

    public static final MapCodec<CuringBarrelBlock> CODEC = simpleCodec(CuringBarrelBlock::new);

    /** 0 = vacio, 1 = curando, 2 = listo. Solo para que se vea por fuera. */
    public static final IntegerProperty CURE_STAGE = IntegerProperty.create("cure_stage", 0, 2);

    public CuringBarrelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(CURE_STAGE, 0));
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
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(CURE_STAGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CuringBarrelBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.curingBarrel(), CuringBarrelBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CuringBarrelBlockEntity barrel)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!barrel.canAccept(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            barrel.insert(stack, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CuringBarrelBlockEntity barrel)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            // Agachado se saca lo que haya aunque no este curado del todo.
            if (player.isSecondaryUseActive()) {
                barrel.retrieve(player);
            } else {
                barrel.takeOrReport(player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Al romperlo se devuelve lo que hubiera dentro. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CuringBarrelBlockEntity barrel) {
            barrel.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
