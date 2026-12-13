package com.elthisboy.highcraft.neoforge;

import com.elthisboy.highcraft.client.HighOverlay;
import com.elthisboy.highcraft.compat.NeoCompat;
import net.neoforged.bus.api.IEventBus;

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
        NeoCompat.addHud(graphics -> HighOverlay.render(graphics, graphics.guiWidth(), graphics.guiHeight()));
        NeoCompat.registerDryingRackScreen(modEventBus);
        // Boton "Config" en la lista de mods.
        net.neoforged.fml.ModList.get().getModContainerById(com.elthisboy.highcraft.HighCraft.MOD_ID).ifPresent(
                container -> container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                        (mod, parent) -> new com.elthisboy.highcraft.client.HighCraftConfigScreen(parent)));
    }
}
