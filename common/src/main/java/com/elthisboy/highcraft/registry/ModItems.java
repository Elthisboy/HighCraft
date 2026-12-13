package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.content.ModCompostables;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.item.CannabisEdibleItem;
import com.elthisboy.highcraft.content.item.CannabisMaterialItem;
import com.elthisboy.highcraft.content.item.CannabisSeedItem;
import com.elthisboy.highcraft.content.item.PipeItem;
import com.elthisboy.highcraft.content.item.SmokeableItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Todos los items del mod.
 *
 * <p>Las variantes por calidad se declaran en bucle sobre {@link CannabisTier}:
 * para anadir una calidad nueva basta con anadir la constante al enum y sus
 * texturas, modelos y recetas. El orden de declaracion es tambien el orden en el
 * que aparecen en la pestana del creativo.
 *
 * <p>Ojo: {@code RegistryEntry.get()} no se puede usar durante la inicializacion
 * de clases, solo dentro de las lambdas de creacion o ya en juego.
 */
public final class ModItems {

    private static final Map<CannabisTier, RegistryEntry<Item>> LEAVES = new EnumMap<>(CannabisTier.class);
    private static final Map<CannabisTier, RegistryEntry<Item>> DRIED = new EnumMap<>(CannabisTier.class);
    private static final Map<CannabisTier, RegistryEntry<Item>> JOINTS = new EnumMap<>(CannabisTier.class);
    private static final Map<CannabisTier, RegistryEntry<Item>> EDIBLES = new EnumMap<>(CannabisTier.class);
    private static final Map<CannabisTier, RegistryEntry<Item>> BUTTER = new EnumMap<>(CannabisTier.class);
    private static final Map<CannabisTier, RegistryEntry<Item>> COOKIES = new EnumMap<>(CannabisTier.class);
    private static final Map<CannabisTier, RegistryEntry<Item>> TEAS = new EnumMap<>(CannabisTier.class);

    public static final RegistryEntry<Item> CANNABIS_SEED;
    public static final RegistryEntry<Item> BLUNT;
    public static final RegistryEntry<Item> WOOD_PIPE;
    public static final RegistryEntry<Item> FILTER_TIP;
    public static final RegistryEntry<Item> DRYING_RACK;
    public static final RegistryEntry<Item> BONG;
    public static final RegistryEntry<Item> GROW_LAMP;
    public static final RegistryEntry<Item> CURING_BARREL;
    public static final RegistryEntry<Item> ROLLING_TABLE;
    public static final RegistryEntry<Item> RICH_SOIL;
    public static final RegistryEntry<Item> HYDROPONIC_TRAY;
    public static final RegistryEntry<Item> VAPORIZER;

    /** Ticks que cuesta fumarse un blunt: es mas grueso que un porro. */
    private static final int BLUNT_USE_TICKS = 120;

    /**
     * Tope de pila del producto acabado. 64 porros o 64 brownies en un hueco
     * quitaba toda la presion de tener que producir, asi que va a 16.
     */
    private static final int PRODUCT_STACK = 16;

    private static Item.Properties product(ResourceKey<Item> key) {
        return new Item.Properties().setId(key).stacksTo(PRODUCT_STACK);
    }

    static {
        CANNABIS_SEED = register("cannabis_seed",
                key -> new CannabisSeedItem(ModBlocks.CANNABIS_CROP.get(), Mc.compostable(new Item.Properties().setId(key).useItemDescriptionPrefix(), ModCompostables.seedChance())));

        for (CannabisTier tier : CannabisTier.values()) {
            LEAVES.put(tier, register(tier.id("marijuana_leaves"), key -> new CannabisMaterialItem(Mc.compostable(new Item.Properties().setId(key), ModCompostables.leavesChance(tier)), tier, CannabisMaterialItem.Kind.LEAVES)));
        }
        for (CannabisTier tier : CannabisTier.values()) {
            DRIED.put(tier, register(tier.id("dried_marijuana"), key -> new CannabisMaterialItem(Mc.compostable(new Item.Properties().setId(key), ModCompostables.driedChance(tier)), tier, CannabisMaterialItem.Kind.DRIED)));
        }
        for (CannabisTier tier : CannabisTier.values()) {
            JOINTS.put(tier, register(tier.jointId(),
                    key -> new SmokeableItem(product(key), tier, tier.jointUseTicks())));
        }

        BLUNT = register("blunt",
                key -> new SmokeableItem(product(key), CannabisTier.NORMAL, BLUNT_USE_TICKS));
        WOOD_PIPE = register("wood_pipe", key -> new PipeItem(new Item.Properties().setId(key)));

        FILTER_TIP = register("filter_tip", key -> new Item(product(key)));

        // Mantequilla: paso intermedio entre la seca y la comida.
        for (CannabisTier tier : CannabisTier.values()) {
            BUTTER.put(tier, register(tier.id("cannabis_butter"), key -> new CannabisMaterialItem(product(key), tier, CannabisMaterialItem.Kind.BUTTER)));
        }
        for (CannabisTier tier : CannabisTier.values()) {
            EDIBLES.put(tier, register(tier.id("cannabis_brownie"),
                    key -> new CannabisEdibleItem(product(key), tier)));
        }
        for (CannabisTier tier : CannabisTier.values()) {
            COOKIES.put(tier, register(tier.id("cannabis_cookie"),
                    key -> new CannabisEdibleItem(product(key), tier)));
        }
        for (CannabisTier tier : CannabisTier.values()) {
            TEAS.put(tier, register(tier.id("cannabis_tea"),
                    key -> new com.elthisboy.highcraft.content.item.CannabisTeaItem(
                            new Item.Properties().setId(key).stacksTo(16), tier)));
        }

        DRYING_RACK = register("drying_rack",
                key -> new BlockItem(ModBlocks.DRYING_RACK.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        BONG = register("bong",
                key -> new BlockItem(ModBlocks.BONG.get(), product(key).useBlockDescriptionPrefix()));
        GROW_LAMP = register("grow_lamp",
                key -> new BlockItem(ModBlocks.GROW_LAMP.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        CURING_BARREL = register("curing_barrel",
                key -> new BlockItem(ModBlocks.CURING_BARREL.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        ROLLING_TABLE = register("rolling_table",
                key -> new BlockItem(ModBlocks.ROLLING_TABLE.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        RICH_SOIL = register("rich_soil",
                key -> new BlockItem(ModBlocks.RICH_SOIL.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        HYDROPONIC_TRAY = register("hydroponic_tray",
                key -> new BlockItem(ModBlocks.HYDROPONIC_TRAY.get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        VAPORIZER = register("vaporizer",
                key -> new BlockItem(ModBlocks.VAPORIZER.get(), product(key).useBlockDescriptionPrefix()));
    }

    private ModItems() {
    }

    private static RegistryEntry<Item> register(String name, Function<ResourceKey<Item>, ? extends Item> factory) {
        return ModRegistries.registerKeyed(Registries.ITEM, name, factory);
    }

    public static void init() {
    }

    // ── Acceso por calidad ───────────────────────────────────────────────────

    public static Item leaves(CannabisTier tier) {
        return LEAVES.get(tier).get();
    }

    public static Item dried(CannabisTier tier) {
        return DRIED.get(tier).get();
    }

    public static Item joint(CannabisTier tier) {
        return JOINTS.get(tier).get();
    }

    public static Item edible(CannabisTier tier) {
        return EDIBLES.get(tier).get();
    }

    public static Item tea(CannabisTier tier) {
        return TEAS.get(tier).get();
    }

    public static Item butter(CannabisTier tier) {
        return BUTTER.get(tier).get();
    }

    public static Item cookie(CannabisTier tier) {
        return COOKIES.get(tier).get();
    }

    // ── Reconocimiento de material ───────────────────────────────────────────

    /** Calidad de unas hojas, o {@code null} si el stack no son hojas del mod. */
    @Nullable
    public static CannabisTier tierOfLeaves(ItemStack stack) {
        return tierOf(LEAVES, stack);
    }

    /** Calidad de una marihuana seca, o {@code null} si el stack no lo es. */
    @Nullable
    public static CannabisTier tierOfDried(ItemStack stack) {
        return tierOf(DRIED, stack);
    }

    @Nullable
    private static CannabisTier tierOf(Map<CannabisTier, RegistryEntry<Item>> lookup, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (Map.Entry<CannabisTier, RegistryEntry<Item>> entry : lookup.entrySet()) {
            if (stack.is(entry.getValue().get())) {
                return entry.getKey();
            }
        }
        return null;
    }
}
