package com.elthisboy.highcraft.neoforge;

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
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

@Mod(HighCraft.MOD_ID)
public final class HighCraftNeoForge {

    public HighCraftNeoForge(IEventBus modEventBus, Dist dist) {
        HighCraftConfig.load(FMLPaths.CONFIGDIR.get());
        NeoForgePlatform platform = new NeoForgePlatform();
        Platform.install(platform);
        Platform.installMenus(platform);
        HighCraft.bootstrap();

        modEventBus.addListener(HighCraftNeoForge::onRegister);
        modEventBus.addListener(HighCraftNeoForge::onCommonSetup);
        if (net.neoforged.fml.ModList.get().isLoaded("computercraft")) {
            com.elthisboy.highcraft.compat.cc.HighCraftPeripherals.register();
        }
        // The One Probe, opcional: se le pasa el proveedor solo si esta cargado.
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.InterModEnqueueEvent event) -> {
            if (net.neoforged.fml.ModList.get().isLoaded("theoneprobe")) {
                net.neoforged.fml.InterModComms.sendTo("theoneprobe", "getTheOneProbe",
                        com.elthisboy.highcraft.neoforge.compat.TheOneProbeCompat::new);
            }
        });

        NeoForge.EVENT_BUS.addListener(HighCraftNeoForge::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(HighCraftNeoForge::onServerTick);
        NeoForge.EVENT_BUS.addListener(HighCraftNeoForge::onServerStopped);

        if (dist.isClient()) {
            HighCraftNeoForgeClient.init(modEventBus);
        }

        HighCraft.LOGGER.info("{} cargado en NeoForge.", HighCraft.MOD_NAME);
    }

    /**
     * En NeoForge los registros vanilla estan congelados fuera de este evento, asi
     * que aqui es donde se vuelca lo declarado en el modulo comun.
     */
    private static void onRegister(RegisterEvent event) {
        ResourceKey<? extends Registry<?>> registryKey = event.getRegistryKey();

        for (RegistryEntry<?> entry : ModRegistries.entriesFor(registryKey)) {
            registerEntry(event, entry);
        }

        if (Registries.CREATIVE_MODE_TAB.equals(registryKey)) {
            event.register(Registries.CREATIVE_MODE_TAB, ModCreativeTab.ID, HighCraftNeoForge::buildCreativeTab);
        }

        // El secadero como puesto de trabajo del aldeano traficante. NeoForge
        // reconstruye solo el mapa de estado de bloque a punto de interes, asi que
        // basta con registrar el tipo.
        if (Registries.POINT_OF_INTEREST_TYPE.equals(registryKey)) {
            event.register(Registries.POINT_OF_INTEREST_TYPE, ModVillagers.TRADER_POI.identifier(),
                    () -> new PoiType(
                            Set.copyOf(ModBlocks.DRYING_RACK.get().getStateDefinition().getPossibleStates()),
                            ModVillagers.POI_TICKET_COUNT,
                            ModVillagers.POI_SEARCH_DISTANCE));
        }
    }

    /** La tabla de la compostera no es concurrente: hay que tocarla en el hilo principal. */
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModCompostables.register();
            ModCauldronRecipes.register();
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerEntry(RegisterEvent event, RegistryEntry<?> entry) {
        event.register((ResourceKey) entry.key().registryKey(), entry.id(), (Supplier) entry::createOrGet);
    }

    private static CreativeModeTab buildCreativeTab() {
        return CreativeModeTab.builder()
                .title(ModCreativeTab.title())
                .icon(ModCreativeTab::icon)
                .displayItems((parameters, output) -> ModCreativeTab.appendItems(output::accept))
                .build();
    }

    private static void onVillagerTrades(VillagerTradesEvent event) {
        if (!event.getType().equals(ModVillagers.CANNABIS_TRADER.key())) {
            return;
        }
        ModTrades.byLevel().forEach((level, listings) -> {
            List<VillagerTrades.ItemListing> forLevel = event.getTrades().get(level);
            if (forLevel != null) {
                forLevel.addAll(listings);
            }
        });
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        ServerScheduler.tick(event.getServer());
        Market.tick(event.getServer());
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        ServerScheduler.clear();
    }
}
