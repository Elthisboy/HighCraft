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

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

public final class ModBlocks {

    public static final RegistryEntry<Block> CANNABIS_CROP = register("cannabis_crop",
            key -> new CannabisCropBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryEntry<Block> DRYING_RACK = register("drying_rack",
            key -> new DryingRackBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .strength(0.5F)
                    .sound(SoundType.BAMBOO)
                    .randomTicks()
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryEntry<Block> BONG = register("bong",
            key -> new BongBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .strength(0.5F, 2.0F)
                    .sound(SoundType.GLASS)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryEntry<Block> GROW_LAMP = register("grow_lamp",
            key -> new GrowLampBlock(BlockBehaviour.Properties.of().setId(key)
                    .strength(1.5F, 3.0F)
                    .sound(SoundType.LANTERN)
                    .lightLevel(state -> 15)
                    // El panel ya no ocupa el bloque entero: sin esto se le comen
                    // las caras contra los bloques de al lado.
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final RegistryEntry<Block> CURING_BARREL = register("curing_barrel",
            key -> new CuringBarrelBlock(BlockBehaviour.Properties.of().setId(key)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    public static final RegistryEntry<Block> ROLLING_TABLE = register("rolling_table",
            key -> new RollingTableBlock(BlockBehaviour.Properties.of().setId(key)
                    .noOcclusion()
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    /** Sustrato abonado: tierra de cultivo que no se seca y hace crecer mas rapido. */
    public static final RegistryEntry<Block> RICH_SOIL = register("rich_soil",
            key -> new Block(BlockBehaviour.Properties.of().setId(key)
                    .mapColor(MapColor.DIRT)
                    .strength(0.6F)
                    .sound(SoundType.ROOTED_DIRT)));

    /** Bandeja hidroponica: con agua, la mejor tierra para el cultivo. */
    public static final RegistryEntry<Block> HYDROPONIC_TRAY = register("hydroponic_tray",
            key -> new com.elthisboy.highcraft.content.block.HydroponicTrayBlock(
                    BlockBehaviour.Properties.of().setId(key)
                            .mapColor(MapColor.METAL)
                            .noOcclusion()
                            .strength(1.5F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)));

    /** Vaporizador de mesa: tres caladas suaves por cogollo. */
    public static final RegistryEntry<Block> VAPORIZER = register("vaporizer",
            key -> new com.elthisboy.highcraft.content.block.VaporizerBlock(
                    BlockBehaviour.Properties.of().setId(key)
                            .mapColor(MapColor.METAL)
                            .noOcclusion()
                            .strength(1.0F)
                            .sound(SoundType.COPPER)
                            .pushReaction(PushReaction.DESTROY)));

    private ModBlocks() {
    }

    private static RegistryEntry<Block> register(String name, Function<ResourceKey<Block>, ? extends Block> factory) {
        return ModRegistries.registerKeyed(Registries.BLOCK, name, factory);
    }

    public static void init() {
    }
}
