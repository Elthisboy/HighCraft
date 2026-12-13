package com.elthisboy.highcraft.compat.rei;

import com.elthisboy.highcraft.compat.CannabisProcess;
import com.elthisboy.highcraft.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** La misma categoria que en JEI: ingredientes, estacion, resultado y una explicacion. */
public class CannabisProcessCategory implements DisplayCategory<CannabisProcessDisplay> {

    public static final CategoryIdentifier<CannabisProcessDisplay> ID = CategoryIdentifier.of("highcraft", "process");

    private static final int WIDTH = 150;
    private static final int INPUT_X = 4;
    private static final int STATION_X = 54;
    private static final int OUTPUT_X = 108;
    private static final int ROW_Y = 4;
    private static final int TEXT_Y = 26;
    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 4;
    private static final int TEXT_WIDTH = WIDTH - PADDING * 2;

    /**
     * REI tambien usa un alto por categoria: el de la explicacion mas larga. Se
     * calcula la primera vez que se pinta: REI crea la categoria en un hilo
     * suyo, y medir texto ahi sube letras a la GPU desde el hilo equivocado.
     */
    private int height;

    private static List<FormattedCharSequence> wrap(CannabisProcess process) {
        return Minecraft.getInstance().font.split(process.hint(), TEXT_WIDTH);
    }

    @Override
    public CategoryIdentifier<? extends CannabisProcessDisplay> getCategoryIdentifier() {
        return ID;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("highcraft.jei.process");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(new ItemStack(ModItems.DRYING_RACK.get()));
    }

    @Override
    public int getDisplayWidth(CannabisProcessDisplay display) {
        return WIDTH + 8;
    }

    @Override
    public int getDisplayHeight() {
        if (this.height == 0) {
            int lines = 1;
            for (CannabisProcess process : CannabisProcess.all()) {
                lines = Math.max(lines, wrap(process).size());
            }
            this.height = TEXT_Y + lines * LINE_HEIGHT + PADDING + 8;
        }
        return this.height;
    }

    @Override
    public List<Widget> setupDisplay(CannabisProcessDisplay display, Rectangle bounds) {
        CannabisProcess process = display.process();
        int left = bounds.x + 4;
        int top = bounds.y + 4;
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));

        int x = left + INPUT_X;
        for (ItemStack input : process.inputs()) {
            widgets.add(Widgets.createSlot(new Point(x, top + ROW_Y)).entries(EntryIngredients.of(input)).markInput());
            x += 20;
        }
        widgets.add(Widgets.createSlot(new Point(left + STATION_X, top + ROW_Y))
                .entries(EntryIngredients.of(process.workstation())));
        widgets.add(Widgets.createArrow(new Point(left + STATION_X + 22, top + ROW_Y)));
        widgets.add(Widgets.createSlot(new Point(left + OUTPUT_X, top + ROW_Y))
                .entries(EntryIngredients.of(process.output())).markOutput());

        List<FormattedCharSequence> lines = wrap(process);
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
            int y = top + TEXT_Y;
            for (FormattedCharSequence line : lines) {
                graphics.drawString(Minecraft.getInstance().font, line, left + PADDING, y, 0xFF404040, false);
                y += LINE_HEIGHT;
            }
        }));
        return widgets;
    }
}
