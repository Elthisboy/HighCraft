package com.elthisboy.highcraft.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Pantalla de contenedor: aisla las firmas de dibujo, que cambian en 26.4. */
public abstract class ContainerScreenBase<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

    protected ContainerScreenBase(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    /** Fondo de la ventana (debajo de los slots). */
    protected abstract void drawBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    /** Encima de todo: tooltips propios. */
    protected abstract void drawOverlay(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    /** Trozo de una textura de 256 x 256. */
    protected static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                               float u, float v, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, 256, 256);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawBackground(graphics, mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawOverlay(graphics, mouseX, mouseY);
    }
}
