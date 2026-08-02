package com.elthisboy.highcraft.compat.emi;

import com.elthisboy.highcraft.compat.CannabisProcess;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Un paso del mod pintado en EMI. */
public class CannabisProcessEmiRecipe implements EmiRecipe {

    private static final int WIDTH = 150;

    /** Alto de la fila de ingredientes, antes del texto. */
    private static final int ROW_HEIGHT = 26;

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 4;
    private static final int TEXT_WIDTH = WIDTH - PADDING * 2;

    private final CannabisProcess process;
    private final List<EmiIngredient> inputs;
    private final List<EmiStack> outputs;
    private final List<EmiIngredient> catalysts;

    public CannabisProcessEmiRecipe(CannabisProcess process) {
        this.process = process;

        this.inputs = new ArrayList<>();
        for (ItemStack input : process.inputs()) {
            this.inputs.add(EmiStack.of(input));
        }
        this.outputs = List.of(EmiStack.of(process.output()));
        this.catalysts = List.of(EmiStack.of(process.workstation()));
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return HighCraftEmiPlugin.PROCESS_CATEGORY;
    }

    @Override
    public ResourceLocation getId() {
        return this.process.id();
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return this.inputs;
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        return this.catalysts;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return this.outputs;
    }

    @Override
    public int getDisplayWidth() {
        return WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return ROW_HEIGHT + hintLines().size() * LINE_HEIGHT + PADDING;
    }

    /**
     * La explicacion partida en lineas.
     *
     * <p>{@code addText} de EMI no envuelve el texto: pinta una sola linea y lo
     * que sobra se sale del panel. Hay que partirlo con la fuente.
     */
    private List<FormattedCharSequence> hintLines() {
        return Minecraft.getInstance().font.split(this.process.hint(), TEXT_WIDTH);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int x = 0;
        for (EmiIngredient input : this.inputs) {
            widgets.addSlot(input, x, 4);
            x += 20;
        }

        // El bloque donde se hace, marcado como catalizador.
        widgets.addSlot(this.catalysts.get(0), 54, 4).catalyst(true);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 78, 6);
        widgets.addSlot(this.outputs.get(0), 108, 4).recipeContext(this);

        int y = ROW_HEIGHT;
        for (FormattedCharSequence line : hintLines()) {
            widgets.addText(line, PADDING, y, 0x404040, false);
            y += LINE_HEIGHT;
        }
    }
}
