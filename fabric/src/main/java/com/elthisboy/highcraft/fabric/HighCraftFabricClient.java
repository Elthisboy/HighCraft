package com.elthisboy.highcraft.fabric;

import com.elthisboy.highcraft.client.DryingRackScreen;
import com.elthisboy.highcraft.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.client.HighCraftClient;
import com.elthisboy.highcraft.client.HighOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

public final class HighCraftFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        for (Block block : HighCraftClient.cutoutBlocks()) {
            BlockRenderLayerMap.putBlock(block, ChunkSectionLayer.CUTOUT);
        }
        for (Block block : HighCraftClient.translucentBlocks()) {
            BlockRenderLayerMap.putBlock(block, ChunkSectionLayer.TRANSLUCENT);
        }

        MenuScreens.register(ModMenus.dryingRack(), DryingRackScreen::new);

        // Los modelos de "en uso" de porros y pipa van en assets/highcraft/items/*.json.
        HudElementRegistry.addLast(HighCraft.id("high_overlay"), (graphics, tickCounter) ->
                HighOverlay.render(graphics, graphics.guiWidth(), graphics.guiHeight()));
    }
}
