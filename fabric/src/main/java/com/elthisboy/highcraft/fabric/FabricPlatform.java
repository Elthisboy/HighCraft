package com.elthisboy.highcraft.fabric;

import com.elthisboy.highcraft.platform.Platform;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Implementacion de {@link Platform} para Fabric.
 *
 * <p>Aqui {@code BlockEntityType.BlockEntitySupplier} si es accesible, gracias al
 * access widener transitivo de Fabric API.
 */
final class FabricPlatform implements Platform.BlockEntityTypeBuilder {

    @Override
    public <T extends BlockEntity> BlockEntityType<T> build(Platform.BlockEntityFactory<T> factory, Block... blocks) {
        return BlockEntityType.Builder.<T>of(factory::create, blocks).build(null);
    }
}
