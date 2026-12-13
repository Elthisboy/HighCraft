package com.elthisboy.highcraft.content.blockentity;

import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cerebro de la lampara de cultivo.
 *
 * <p>Cada {@code growLampInterval} ticks elige posiciones al azar dentro de su
 * radio y hace crecer un poco lo que encuentre. Funciona con cualquier planta que
 * acepte polvo de hueso, no solo con el cannabis.
 */
public class GrowLampBlockEntity extends BlockEntity {

    /** Las particulas verdes del polvo de hueso. */
    private static final int BONEMEAL_PARTICLES = 2005;

    private int cooldown;

    public GrowLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GROW_LAMP.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrowLampBlockEntity lamp) {
        HighCraftConfig config = HighCraftConfig.get();

        if (++lamp.cooldown < config.growLampInterval) {
            return;
        }
        lamp.cooldown = 0;

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        int radius = config.growLampRadius;
        RandomSource random = serverLevel.random;

        for (int attempt = 0; attempt < config.growLampAttempts; attempt++) {
            BlockPos target = pos.offset(
                    random.nextInt(radius * 2 + 1) - radius,
                    random.nextInt(3) - 2,
                    random.nextInt(radius * 2 + 1) - radius);
            grow(serverLevel, target, random);
        }
    }

    private static void grow(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BonemealableBlock growable)) {
            return;
        }
        // Planta esperando a florecer: en vez de crecer, a veces gana rendimiento.
        if (CannabisCropBlock.isHeldInGrowth(level, pos, state)) {
            CannabisCropBlock.growthBoost(level, pos, state, random);
            return;
        }
        if (!growable.isValidBonemealTarget(level, pos, state) || !growable.isBonemealSuccess(level, random, pos, state)) {
            return;
        }

        growable.performBonemeal(level, random, pos, state);
        level.levelEvent(BONEMEAL_PARTICLES, pos, 0);
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                2, 0.2D, 0.2D, 0.2D, 0.0D);
    }
}
