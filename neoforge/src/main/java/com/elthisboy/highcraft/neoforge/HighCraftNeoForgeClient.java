package com.elthisboy.highcraft.neoforge;

import com.elthisboy.highcraft.client.HighCraftClient;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.client.HighOverlay;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Parte de cliente en NeoForge.
 *
 * <p>Esta clase solo se toca desde el constructor del mod cuando estamos en el
 * cliente, asi que en un servidor dedicado ni se carga.
 */
public final class HighCraftNeoForgeClient {

    private HighCraftNeoForgeClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HighCraftNeoForgeClient::onClientSetup);
        NeoForge.EVENT_BUS.addListener(HighCraftNeoForgeClient::onRenderGui);
    }

    private static void onRenderGui(RenderGuiEvent.Post event) {
        HighOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Block block : HighCraftClient.cutoutBlocks()) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
            for (Block block : HighCraftClient.translucentBlocks()) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.translucent());
            }

            for (Item item : HighCraftClient.itemsWithUseModel()) {
                ItemProperties.register(item, HighCraftClient.IN_USE, HighCraftClient.IN_USE_PROPERTY);
            }
            ItemProperties.register(ModItems.WOOD_PIPE.get(),
                    HighCraftClient.PIPE_LOAD, HighCraftClient.PIPE_LOAD_PROPERTY);
        });
    }
}
