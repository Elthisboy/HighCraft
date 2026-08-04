package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.content.block.BongBlock;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.block.CuringBarrelBlock;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.block.RollingTableBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

public final class ModBlocks {

    public static final RegistryEntry<Block> CANNABIS_CROP = register("cannabis_crop",
            () -> new CannabisCropBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryEntry<Block> DRYING_RACK = register("drying_rack",
            () -> new DryingRackBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .strength(0.5F)
                    .sound(SoundType.BAMBOO)
                    .randomTicks()
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryEntry<Block> BONG = register("bong",
            () -> new BongBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .strength(0.5F, 2.0F)
                    .sound(SoundType.GLASS)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryEntry<Block> GROW_LAMP = register("grow_lamp",
            () -> new GrowLampBlock(BlockBehaviour.Properties.of()
                    .strength(1.5F, 3.0F)
                    .sound(SoundType.LANTERN)
                    .lightLevel(state -> 15)
                    // El panel ya no ocupa el bloque entero: sin esto se le comen
                    // las caras contra los bloques de al lado.
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final RegistryEntry<Block> CURING_BARREL = register("curing_barrel",
            () -> new CuringBarrelBlock(BlockBehaviour.Properties.of()
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    public static final RegistryEntry<Block> ROLLING_TABLE = register("rolling_table",
            () -> new RollingTableBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    private ModBlocks() {
    }

    private static RegistryEntry<Block> register(String name, Supplier<? extends Block> factory) {
        return ModRegistries.register(Registries.BLOCK, name, factory);
    }

    public static void init() {
    }
}
