package com.elthisboy.highcraft.neoforge;

import com.elthisboy.highcraft.client.DryingRackScreen;
import com.elthisboy.highcraft.registry.ModMenus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import com.elthisboy.highcraft.client.HighOverlay;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Parte de cliente en NeoForge.
 *
 * <p>Esta clase solo se toca desde el constructor del mod cuando estamos en el
 * cliente, asi que en un servidor dedicado ni se carga. Las capas de render
 * (cutout/translucent) van en el {@code render_type} de cada modelo de bloque.
 */
public final class HighCraftNeoForgeClient {

    private HighCraftNeoForgeClient() {
    }

    public static void init(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(HighCraftNeoForgeClient::onRenderGui);
        modEventBus.addListener(HighCraftNeoForgeClient::onMenuScreens);
        // Boton "Config" en la lista de mods.
        net.neoforged.fml.ModList.get().getModContainerById(com.elthisboy.highcraft.HighCraft.MOD_ID).ifPresent(
                container -> container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                        (mod, parent) -> new com.elthisboy.highcraft.client.HighCraftConfigScreen(parent)));
    }

    private static void onMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.dryingRack(), DryingRackScreen::new);
    }

    private static void onRenderGui(RenderGuiEvent.Post event) {
        HighOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
    }
}
