package com.elthisboy.highcraft.fabric;

import com.elthisboy.highcraft.client.DryingRackScreen;
import com.elthisboy.highcraft.client.HighCraftClient;
import com.elthisboy.highcraft.client.HighOverlay;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class HighCraftFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        for (Block block : HighCraftClient.cutoutBlocks()) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
        }
        for (Block block : HighCraftClient.translucentBlocks()) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.translucent());
        }

        MenuScreens.register(ModMenus.dryingRack(), DryingRackScreen::new);

        // En 1.21.1 el modelo "en uso" va por propiedades de item (overrides).
        for (Item item : HighCraftClient.itemsWithUseModel()) {
            ItemProperties.register(item, HighCraftClient.IN_USE, HighCraftClient.IN_USE_PROPERTY);
        }
        ItemProperties.register(ModItems.WOOD_PIPE.get(),
                HighCraftClient.PIPE_LOAD, HighCraftClient.PIPE_LOAD_PROPERTY);

        HudRenderCallback.EVENT.register((graphics, tickCounter) ->
                HighOverlay.render(graphics, graphics.guiWidth(), graphics.guiHeight()));
    }
}
