package com.elthisboy.highcraft.fabric;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.client.HighOverlay;
import com.elthisboy.highcraft.compat.FabricCompat;
import net.fabricmc.api.ClientModInitializer;

public final class HighCraftFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Desde 26.1 la capa (cutout/translucida) sale de la transparencia de la textura.
        FabricCompat.registerDryingRackScreen();

        // Los modelos de "en uso" de porros y pipa van en assets/highcraft/items/*.json.
        FabricCompat.addHud(HighCraft.id("high_overlay"), graphics ->
                HighOverlay.render(graphics, graphics.guiWidth(), graphics.guiHeight()));
    }
}
