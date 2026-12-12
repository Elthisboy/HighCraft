package com.elthisboy.highcraft.compat;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/** Lo que cambia en Fabric API entre versiones de 26.x. Esta copia: 26.3. */
public final class FabricCompat {

    private FabricCompat() {
    }

    /** Capa del HUD al final de la lista. */
    public static void addHud(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
        HudElementRegistry.addLast(id, (gfx, delta) -> draw.accept(gfx));
    }

    /**
     * Punto de interes (puesto de trabajo de aldeano). Hay que registrar el tipo y
     * ademas rellenar el mapa privado de vanilla de estado de bloque a tipo.
     */
    public static void registerPoi(Identifier id, int maxTickets, int validRange, Block block) {
        PoiHelper.register(id, maxTickets, validRange, block);
    }
}
