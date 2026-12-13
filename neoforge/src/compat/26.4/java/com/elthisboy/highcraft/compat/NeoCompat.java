package com.elthisboy.highcraft.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.function.Consumer;

/** Lo que cambia en NeoForge entre versiones de 26.x. Esta copia: 26.4. */
public final class NeoCompat {

    private NeoCompat() {
    }

    /** Dibuja sobre el HUD despues de vanilla. */
    public static void addHud(Consumer<GuiGraphicsExtractor> draw) {
        NeoForge.EVENT_BUS.addListener(RenderHudEvent.Post.class, event -> draw.accept(event.getGuiGraphics()));
    }

    private static final net.neoforged.neoforge.client.registries.DependentDeferredRegister.MenuScreen SCREENS =
            net.neoforged.neoforge.client.registries.DependentDeferredRegister.createMenuScreens(
                    com.elthisboy.highcraft.HighCraft.MOD_ID);

    /** Pantalla del secadero. En 26.4 las pantallas de menu son un registro de cliente. */
    public static void registerDryingRackScreen(net.neoforged.bus.api.IEventBus modEventBus) {
        SCREENS.registerScreen(net.neoforged.neoforge.registries.DeferredHolder.create(
                        net.minecraft.core.registries.Registries.MENU, com.elthisboy.highcraft.HighCraft.id("drying_rack")),
                com.elthisboy.highcraft.client.DryingRackScreen::new);
        SCREENS.register(modEventBus);
    }
}
