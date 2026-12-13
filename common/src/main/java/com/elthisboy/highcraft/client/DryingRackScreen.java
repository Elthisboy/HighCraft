package com.elthisboy.highcraft.client;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.blockentity.DryingRackBlockEntity;
import com.elthisboy.highcraft.content.menu.DryingRackMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Pantalla del secadero: una flecha por tendedero que se llena con el secado, y un
 * sol o una nube segun le de el sol (rapido pero arriesga la calidad) o no.
 */
public class DryingRackScreen extends AbstractContainerScreen<DryingRackMenu> {

    private static final Identifier TEXTURE = HighCraft.id("textures/gui/drying_rack.png");

    /** Flecha llena, en la textura: 8 x 16 en (176, 0). */
    private static final int ARROW_U = 176;
    private static final int ARROW_W = 8;
    private static final int ARROW_H = 16;
    /** Iconos de 16 x 16: sol en (176, 16) y sombra en (192, 16). */
    private static final int ICON_V = 16;
    private static final int ICON_X = 150;
    private static final int ICON_Y = 36;

    public DryingRackScreen(DryingRackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);

        for (int rack = 0; rack < DryingRackBlockEntity.RACKS; rack++) {
            int filled = menu.stage(rack) * ARROW_H / DryingRackBlock.READY_STAGE;
            if (filled > 0) {
                int column = x + DryingRackMenu.FIRST_COLUMN + rack * DryingRackMenu.COLUMN_STEP + 4;
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, column, y + DryingRackMenu.INPUT_Y + 17,
                        ARROW_U, 0.0F, ARROW_W, filled, 256, 256);
            }
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + ICON_X, y + ICON_Y,
                menu.sunny() ? 176.0F : 192.0F, ICON_V, 16, 16, 256, 256);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (isHovering(ICON_X, ICON_Y, 16, 16, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(Component.translatable(
                    menu.sunny() ? "highcraft.jade.rack.sunny" : "highcraft.jade.rack.shaded"), mouseX, mouseY);
        }
    }
}
