package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.config.HighCraftConfig;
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
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Bong: colocon en area para varios jugadores a la vez.
 *
 * <p>Uso:
 * <ol>
 *   <li>Clic derecho con un cubo de agua para llenarlo.</li>
 *   <li>Clic derecho con marihuana seca de cualquier calidad para cargarlo.</li>
 *   <li>Clic derecho con la mano vacia: todos los jugadores en {@link #EFFECT_RADIUS}
 *       bloques se colocan y se gasta la carga.</li>
 * </ol>
 *
 * <p>Respecto a la version anterior: la carga recuerda la calidad usada (antes
 * siempre daba calidad normal) y las particulas se envian desde el servidor, asi
 * que ahora las ven todos los jugadores y no solo quien lo usa.
 */
public class BongBlock extends Block {

    public static final MapCodec<BongBlock> CODEC = simpleCodec(BongBlock::new);

    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    /**
     * 0 = sin carga; 1..n = calidad cargada (ordinal de {@link CannabisTier} + 1).
     *
     * <p>El maximo sale del enum, no de un numero fijo: con el 3 de antes,
     * cargar marihuana legendary crasheaba.
     */
    public static final IntegerProperty CHARGE =
            IntegerProperty.create("charge", 0, CannabisTier.values().length);

    private static final int SMOKE_RING_POINTS = 20;

    /**
     * Forma real del bong: bulbo, cuello y la cazoleta que sobresale.
     *
     * <p>Igual que en el secadero, sin esto el juego lo trataria como un cubo
     * macizo y taparia la luz del cielo.
     */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 7.0D, 12.0D),
            Block.box(5.5D, 7.0D, 5.5D, 10.5D, 15.5D, 10.5D),
            Block.box(11.5D, 3.5D, 6.5D, 15.5D, 7.5D, 9.5D));

    public BongBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(FILLED, false)
                .setValue(CHARGE, 0));
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED, CHARGE);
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
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    // ── Llenar de agua / cargar con material ─────────────────────────────────

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        boolean filled = state.getValue(FILLED);

        if (!filled && stack.is(Items.WATER_BUCKET)) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, state.setValue(FILLED, true));
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (filled && state.getValue(CHARGE) == 0) {
            CannabisTier tier = ModItems.tierOfDried(stack);
            if (tier != null) {
                if (!level.isClientSide) {
                    level.setBlockAndUpdate(pos, state.setValue(CHARGE, tier.ordinal() + 1));
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.6F, 0.9F);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    // ── Fumar ────────────────────────────────────────────────────────────────

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!state.getValue(FILLED) || state.getValue(CHARGE) == 0) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            activate(serverLevel, pos, tierOf(state));
            level.setBlockAndUpdate(pos, state.setValue(CHARGE, 0));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void activate(ServerLevel level, BlockPos pos, CannabisTier tier) {
        AABB area = new AABB(pos).inflate(HighCraftConfig.get().bongRadius);
        List<Player> nearby = level.getEntitiesOfClass(Player.class, area, player -> true);
        for (Player player : nearby) {
            CannabisEffects.applyHigh(player, tier, tier.bongDuration(), false,
                    com.elthisboy.highcraft.config.HighCraftConfig.get().bongToleranceGain);
        }

        level.playSound(null, pos, ModSounds.BONG_BUBBLE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);

        double centerX = pos.getX() + 0.5D;
        double centerY = pos.getY() + 1.2D;
        double centerZ = pos.getZ() + 0.5D;
        for (int i = 0; i < SMOKE_RING_POINTS; i++) {
            double angle = i * (Math.PI * 2 / SMOKE_RING_POINTS);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    centerX + Math.cos(angle) * 0.6D,
                    centerY,
                    centerZ + Math.sin(angle) * 0.6D,
                    1, 0.0D, 0.02D, 0.0D, 0.01D);
        }
    }

    /** Calidad cargada actualmente. */
    public static CannabisTier tierOf(BlockState state) {
        int charge = state.getValue(CHARGE);
        if (charge <= 0 || charge > CannabisTier.values().length) {
            return CannabisTier.NORMAL;
        }
        return CannabisTier.values()[charge - 1];
    }
}
