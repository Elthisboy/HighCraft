package com.elthisboy.highcraft.fabric;

import com.elthisboy.highcraft.content.market.Market;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.ModCauldronRecipes;
import com.elthisboy.highcraft.content.ModCompostables;
import com.elthisboy.highcraft.content.villager.ModTrades;
import com.elthisboy.highcraft.platform.Platform;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModCreativeTab;
import com.elthisboy.highcraft.registry.ModRegistries;
import com.elthisboy.highcraft.registry.ModVillagers;
import com.elthisboy.highcraft.registry.RegistryEntry;
import com.elthisboy.highcraft.util.ServerScheduler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class HighCraftFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        HighCraftConfig.load(FabricLoader.getInstance().getConfigDir());
        FabricPlatform platform = new FabricPlatform();
        Platform.install(platform);
        if (FabricLoader.getInstance().isModLoaded("computercraft")) {
            com.elthisboy.highcraft.compat.cc.HighCraftPeripherals.register();
        }
        Platform.installMenus(platform);
        HighCraft.bootstrap();

        flushRegistries();
        ModCompostables.register();
        ModCauldronRecipes.register();
        registerPointOfInterest();
        registerTrades();
        registerCreativeTab();
        registerWildCannabis();

        ServerTickEvents.END_SERVER_TICK.register(ServerScheduler::tick);
        ServerTickEvents.END_SERVER_TICK.register(Market::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerScheduler.clear());

        HighCraft.LOGGER.info("{} cargado en Fabric.", HighCraft.MOD_NAME);
    }

    /** Vuelca todo lo declarado en el modulo comun a los registros de vanilla. */
    @SuppressWarnings("unchecked")
    private static void flushRegistries() {
        for (ResourceKey<? extends Registry<?>> registryKey : ModRegistries.registries()) {
            Registry<Object> registry = (Registry<Object>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
            if (registry == null) {
                HighCraft.LOGGER.error("No existe el registro {}, se omiten sus entradas.", registryKey.identifier());
                continue;
            }
            for (RegistryEntry<?> entry : ModRegistries.entriesFor(registryKey)) {
                Registry.register(registry, entry.id(), entry.createOrGet());
            }
        }
    }

    /**
     * El secadero como puesto de trabajo del aldeano traficante.
     *
     * <p>Se usa el helper de Fabric en vez de registrar el {@code PoiType} a mano
     * porque vanilla guarda ademas un mapa privado de estado de bloque a punto de
     * interes que hay que rellenar.
     */
    private static void registerPointOfInterest() {
        PointOfInterestHelper.register(
                ModVillagers.TRADER_POI.identifier(),
                ModVillagers.POI_TICKET_COUNT,
                ModVillagers.POI_SEARCH_DISTANCE,
                ModBlocks.DRYING_RACK.get());
    }

    private static void registerTrades() {
        ModTrades.byLevel().forEach((level, listings) ->
                TradeOfferHelper.registerVillagerOffers(ModVillagers.CANNABIS_TRADER.key(), level,
                        factories -> factories.addAll(listings)));
    }

    private static void registerCreativeTab() {
        CreativeModeTab tab = FabricItemGroup.builder()
                .title(ModCreativeTab.title())
                .icon(ModCreativeTab::icon)
                .displayItems((parameters, output) -> ModCreativeTab.appendItems(output::accept))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ModCreativeTab.ID, tab);
    }

    /**
     * Cannabis silvestre en selvas y pantanos.
     *
     * <p>En NeoForge esto mismo se consigue con un archivo JSON de biome modifier;
     * es la unica parte de la generacion del mundo que no se puede compartir.
     */
    private static void registerWildCannabis() {
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(
                        Biomes.JUNGLE,
                        Biomes.BAMBOO_JUNGLE,
                        Biomes.SPARSE_JUNGLE,
                        Biomes.SWAMP,
                        Biomes.MANGROVE_SWAMP),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                ResourceKey.create(Registries.PLACED_FEATURE, HighCraft.id("wild_cannabis")));
    }
}
