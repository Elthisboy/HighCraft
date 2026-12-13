package com.elthisboy.highcraft.fabric;

import com.elthisboy.highcraft.platform.Platform;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Implementacion de {@link Platform} para Fabric.
 *
 * <p>Aqui {@code BlockEntityType.BlockEntitySupplier} si es accesible, gracias al
 * access widener transitivo de Fabric API.
 */
final class FabricPlatform implements Platform.BlockEntityTypeBuilder, Platform.MenuTypeBuilder {

    @Override
    public <T extends BlockEntity> BlockEntityType<T> build(Platform.BlockEntityFactory<T> factory, Block... blocks) {
        return FabricBlockEntityTypeBuilder.<T>create(factory::create, blocks).build();
    }

    /** El constructor de MenuType lo abre nuestro access widener. */
    @Override
    public <T extends AbstractContainerMenu> MenuType<T> build(Platform.MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.VANILLA_SET);
    }
}
