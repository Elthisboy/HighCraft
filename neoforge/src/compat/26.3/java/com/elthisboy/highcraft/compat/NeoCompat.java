package com.elthisboy.highcraft.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.function.Consumer;

/** Lo que cambia en NeoForge entre versiones de 26.x. Esta copia: 26.3. */
public final class NeoCompat {

    private NeoCompat() {
    }

    /** Dibuja sobre el HUD despues de vanilla. */
    public static void addHud(Consumer<GuiGraphicsExtractor> draw) {
        NeoForge.EVENT_BUS.addListener(RenderGuiEvent.Post.class, event -> draw.accept(event.getGuiGraphics()));
    }
}
