package com.elthisboy.highcraft.neoforge;

import com.elthisboy.highcraft.platform.Platform;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Implementacion de {@link Platform} para NeoForge.
 *
 * <p>NeoForge hace publicos {@code BlockEntityType.BlockEntitySupplier} y el
 * constructor de {@code BlockEntityType}, asi que se usan tal cual.
 */
final class NeoForgePlatform implements Platform.BlockEntityTypeBuilder {

    @Override
    public <T extends BlockEntity> BlockEntityType<T> build(Platform.BlockEntityFactory<T> factory, Block... blocks) {
        return new BlockEntityType<>(factory::create, blocks);
    }
}
