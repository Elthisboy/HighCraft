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
}
