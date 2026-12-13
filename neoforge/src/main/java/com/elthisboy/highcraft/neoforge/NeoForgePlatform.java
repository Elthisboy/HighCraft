package com.elthisboy.highcraft.neoforge;

import com.elthisboy.highcraft.platform.Platform;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Implementacion de {@link Platform} para NeoForge.
 *
 * <p>NeoForge hace publico {@code BlockEntityType.BlockEntitySupplier} con un
 * parche, asi que el builder de vanilla se puede usar tal cual.
 */
final class NeoForgePlatform implements Platform.BlockEntityTypeBuilder, Platform.MenuTypeBuilder {

    @Override
    public <T extends BlockEntity> BlockEntityType<T> build(Platform.BlockEntityFactory<T> factory, Block... blocks) {
        return BlockEntityType.Builder.<T>of(factory::create, blocks).build(null);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> build(Platform.MenuFactory<T> factory) {
        return IMenuTypeExtension.create((id, inventory, buf) -> factory.create(id, inventory));
    }
}
