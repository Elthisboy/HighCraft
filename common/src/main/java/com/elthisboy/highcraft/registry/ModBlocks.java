package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.content.block.BongBlock;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.block.CuringBarrelBlock;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.block.RollingTableBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.resources.ResourceKey;

import java.util.function.Function;

public final class ModBlocks {

    public static final RegistryEntry<Block> CANNABIS_CROP = register("cannabis_crop",
            key -> new CannabisCropBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(Mc.Sounds.CROP)
                    .pushReaction(Mc.PUSH_BREAKS)));

    public static final RegistryEntry<Block> DRYING_RACK = register("drying_rack",
            key -> new DryingRackBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .strength(0.5F)
                    .sound(Mc.Sounds.BAMBOO)
                    .randomTicks()
                    .pushReaction(Mc.PUSH_BREAKS)));

    public static final RegistryEntry<Block> BONG = register("bong",
            key -> new BongBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .strength(0.5F, 2.0F)
                    .sound(Mc.Sounds.GLASS)
                    .pushReaction(Mc.PUSH_BREAKS)));

    public static final RegistryEntry<Block> GROW_LAMP = register("grow_lamp",
            key -> new GrowLampBlock(BlockBehaviour.Properties.of().setId(key)
                    .strength(1.5F, 3.0F)
                    .sound(Mc.Sounds.LANTERN)
                    .lightLevel(state -> 15)
                    // El panel ya no ocupa el bloque entero: sin esto se le comen
                    // las caras contra los bloques de al lado.
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final RegistryEntry<Block> CURING_BARREL = register("curing_barrel",
            key -> new CuringBarrelBlock(BlockBehaviour.Properties.of().setId(key)
                    .strength(2.5F)
                    .sound(Mc.Sounds.WOOD)
                    .ignitedByLava()));

    public static final RegistryEntry<Block> ROLLING_TABLE = register("rolling_table",
            key -> new RollingTableBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .strength(2.0F)
                    .sound(Mc.Sounds.WOOD)
                    .ignitedByLava()));

    private ModBlocks() {
    }

    private static RegistryEntry<Block> register(String name, Function<ResourceKey<Block>, ? extends Block> factory) {
        return ModRegistries.registerKeyed(Registries.BLOCK, name, factory);
    }

    public static void init() {
    }
}
