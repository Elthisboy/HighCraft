package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.HighCraft;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

/**
 * El aldeano traficante y su puesto de trabajo.
 *
 * <p>El {@link PoiType} <b>no</b> se registra aqui: vanilla mantiene un mapa
 * privado de estado de bloque a punto de interes que solo se rellena desde su
 * propia clase, y cada loader lo resuelve a su manera (Fabric tiene
 * {@code PointOfInterestHelper}, NeoForge reconstruye el mapa al congelar el
 * registro). Aqui solo vive la clave, que si es comun.
 */
public final class ModVillagers {

    public static final String TRADER_NAME = "cannabis_trader";

    /** Clave del puesto de trabajo: el secadero. */
    public static final ResourceKey<PoiType> TRADER_POI =
            ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HighCraft.id(TRADER_NAME));

    /** Cuantos aldeanos pueden usar el mismo secadero a la vez. */
    public static final int POI_TICKET_COUNT = 1;

    /** Distancia a la que el aldeano detecta su puesto de trabajo. */
    public static final int POI_SEARCH_DISTANCE = 1;

    public static final RegistryEntry<VillagerProfession> CANNABIS_TRADER =
            ModRegistries.register(Registries.VILLAGER_PROFESSION, TRADER_NAME,
                    () -> new VillagerProfession(
                            // Misma clave de traduccion que en 1.21.1 (los idiomas ya la tienen).
                            Component.translatable("entity.minecraft.villager." + TRADER_NAME),
                            holder -> holder.is(TRADER_POI),
                            holder -> holder.is(TRADER_POI),
                            ImmutableSet.of(),
                            ImmutableSet.of(),
                            SoundEvents.VILLAGER_WORK_FARMER,
                            tradeSets()));

    /** Un trade_set por nivel: data/highcraft/trade_set/cannabis_trader/level_N.json. */
    private static Int2ObjectMap<ResourceKey<TradeSet>> tradeSets() {
        Int2ObjectMap<ResourceKey<TradeSet>> sets = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= MAX_TRADE_LEVEL; level++) {
            sets.put(level, ResourceKey.create(Registries.TRADE_SET,
                    HighCraft.id(TRADER_NAME + "/level_" + level)));
        }
        return sets;
    }

    /** Niveles de profesion del aldeano. */
    public static final int MAX_TRADE_LEVEL = 5;

    private ModVillagers() {
    }

    public static void init() {
    }
}
