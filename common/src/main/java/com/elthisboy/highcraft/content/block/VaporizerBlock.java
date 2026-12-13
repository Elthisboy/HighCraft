package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.effect.CannabisEffects;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vaporizador de mesa. Se carga con un cogollo seco y da {@link #PUFFS} caladas.
 *
 * <p>Es la forma "limpia": un colocon algo mas corto que el bong, con los efectos
 * negativos suavizados como con filtro y un solo punto de tolerancia por calada.
 * Solo afecta a quien lo usa, no a los de alrededor.
 */
public class VaporizerBlock extends Block {

    public static final MapCodec<VaporizerBlock> CODEC = com.elthisboy.highcraft.compat.Mc.blockCodec(VaporizerBlock::new);

    /** 0 = vacio; 1..4 = calidad cargada + 1. */
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 4);

    public static final int PUFFS = 3;
    public static final IntegerProperty PUFFS_LEFT = IntegerProperty.create("puffs", 0, PUFFS);

    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 11.0D, 12.0D);

    public VaporizerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(CHARGE, 0).setValue(PUFFS_LEFT, 0));
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE, PUFFS_LEFT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Cargar: un cogollo seco de cualquier calidad, si esta vacio. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        CannabisTier tier = ModItems.tierOfDried(stack);
        if (tier == null || state.getValue(CHARGE) != 0) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, load(state, tier));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.playSound(null, pos, com.elthisboy.highcraft.compat.Mc.grassPlace(), SoundSource.BLOCKS, 0.5F, 1.1F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Dar una calada con la mano vacia. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (state.getValue(CHARGE) == 0) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            puff(serverLevel, pos, state, player);
        }
        return InteractionResult.SUCCESS;
    }

    public static BlockState load(BlockState state, CannabisTier tier) {
        return state.setValue(CHARGE, tier.ordinal() + 1).setValue(PUFFS_LEFT, PUFFS);
    }

    /** Una calada: colocon suave para quien la da y una carga menos. */
    public static void puff(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        CannabisTier tier = CannabisTier.values()[state.getValue(CHARGE) - 1];
        CannabisEffects.applyHigh(player, tier, tier.bongDuration(), true, 1);
        level.playSound(null, pos, ModSounds.SMOKE_INHALE.get(), SoundSource.PLAYERS, 0.6F, 1.3F);
        level.sendParticles(ParticleTypes.WHITE_SMOKE, pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
                6, 0.08D, 0.05D, 0.08D, 0.01D);
        int left = state.getValue(PUFFS_LEFT) - 1;
        level.setBlockAndUpdate(pos, left <= 0
                ? state.setValue(CHARGE, 0).setValue(PUFFS_LEFT, 0)
                : state.setValue(PUFFS_LEFT, left));
    }
}
