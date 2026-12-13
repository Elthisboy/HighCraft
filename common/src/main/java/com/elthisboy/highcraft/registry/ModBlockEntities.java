package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import com.elthisboy.highcraft.content.blockentity.DryingRackBlockEntity;
import com.elthisboy.highcraft.content.blockentity.GrowLampBlockEntity;
import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
import com.elthisboy.highcraft.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final RegistryEntry<BlockEntityType<?>> GROW_LAMP =
            ModRegistries.register(Registries.BLOCK_ENTITY_TYPE, "grow_lamp",
                    () -> Platform.blockEntityType(GrowLampBlockEntity::new, ModBlocks.GROW_LAMP.get()));

    public static final RegistryEntry<BlockEntityType<?>> CURING_BARREL =
            ModRegistries.register(Registries.BLOCK_ENTITY_TYPE, "curing_barrel",
                    () -> Platform.blockEntityType(CuringBarrelBlockEntity::new, ModBlocks.CURING_BARREL.get()));

    public static final RegistryEntry<BlockEntityType<?>> ROLLING_TABLE =
            ModRegistries.register(Registries.BLOCK_ENTITY_TYPE, "rolling_table",
                    () -> Platform.blockEntityType(RollingTableBlockEntity::new, ModBlocks.ROLLING_TABLE.get()));

    public static final RegistryEntry<BlockEntityType<?>> DRYING_RACK =
            ModRegistries.register(Registries.BLOCK_ENTITY_TYPE, "drying_rack",
                    () -> Platform.blockEntityType(DryingRackBlockEntity::new, ModBlocks.DRYING_RACK.get()));

    private ModBlockEntities() {
    }

    // Tipados comodos para createTickerHelper y para los constructores.

    @SuppressWarnings("unchecked")
    public static BlockEntityType<GrowLampBlockEntity> growLamp() {
        return (BlockEntityType<GrowLampBlockEntity>) GROW_LAMP.get();
    }

    @SuppressWarnings("unchecked")
    public static BlockEntityType<CuringBarrelBlockEntity> curingBarrel() {
        return (BlockEntityType<CuringBarrelBlockEntity>) CURING_BARREL.get();
    }

    @SuppressWarnings("unchecked")
    public static BlockEntityType<RollingTableBlockEntity> rollingTable() {
        return (BlockEntityType<RollingTableBlockEntity>) ROLLING_TABLE.get();
    }

    @SuppressWarnings("unchecked")
    public static BlockEntityType<DryingRackBlockEntity> dryingRack() {
        return (BlockEntityType<DryingRackBlockEntity>) DRYING_RACK.get();
    }

    public static void init() {
    }
}
