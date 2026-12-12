package com.elthisboy.highcraft.compat.jei;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.CannabisProcess;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Categoria unica con todos los pasos del mod que no son recetas de vanilla:
 * secadero, barril de curado, caldero de mantequilla y mesa de liar.
 *
 * <p>Van juntos en una sola pestanha a proposito: son cuatro procesos con la
 * misma forma (entra material, sale material, hace falta un bloque), y separarlos
 * en cuatro categorias llenaria el indice sin aportar nada.
 */
public class CannabisProcessCategory implements IRecipeCategory<CannabisProcess> {

    public static final RecipeType<CannabisProcess> TYPE =
            new RecipeType<>(HighCraft.id("process"), CannabisProcess.class);

    private static final int WIDTH = 150;

    private static final int INPUT_X = 4;
    private static final int STATION_X = 54;
    private static final int OUTPUT_X = 108;
    private static final int ROW_Y = 4;

    /** Donde empieza el texto, bajo la fila de ingredientes. */
    private static final int TEXT_Y = 26;

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 4;
    private static final int TEXT_WIDTH = WIDTH - PADDING * 2;

    private final IDrawable icon;

    /**
     * Alto de la categoria.
     *
     * <p>JEI usa un unico alto para todas las recetas de la categoria, asi que se
     * calcula con la explicacion mas larga: si se queda corto, el texto se sale
     * del recuadro.
     */
    private final int height;

    public CannabisProcessCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableItemStack(new ItemStack(
                com.elthisboy.highcraft.registry.ModItems.DRYING_RACK.get()));
        this.height = TEXT_Y + longestHintLines() * LINE_HEIGHT + PADDING;
    }

    private static int longestHintLines() {
        int max = 1;
        for (CannabisProcess process : CannabisProcess.all()) {
            max = Math.max(max, wrap(process).size());
        }
        return max;
    }

    private static List<FormattedCharSequence> wrap(CannabisProcess process) {
        return Minecraft.getInstance().font.split(process.hint(), TEXT_WIDTH);
    }

    @Override
    public RecipeType<CannabisProcess> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("highcraft.jei.process");
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CannabisProcess process, IFocusGroup focuses) {
        int x = INPUT_X;
        for (ItemStack input : process.inputs()) {
            builder.addSlot(RecipeIngredientRole.INPUT, x, ROW_Y)
                    .addItemStack(input);
            x += 20;
        }

        // El bloque donde se hace: catalizador, no ingrediente.
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, STATION_X, ROW_Y)
                .addItemStack(process.workstation());

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, ROW_Y)
                .addItemStack(process.output());
    }

    @Override
    public void draw(CannabisProcess process, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                     double mouseX, double mouseY) {
        int y = TEXT_Y;
        for (FormattedCharSequence line : wrap(process)) {
            // Color con alfa: desde 1.21.6 el texto con alfa 0 no se dibuja.
            graphics.text(Minecraft.getInstance().font, line, PADDING, y, 0xFF404040, false);
            y += LINE_HEIGHT;
        }
    }

    /** Tipo de ingrediente de los items, para las paginas de informacion. */
    public static mezz.jei.api.ingredients.IIngredientType<ItemStack> itemType() {
        return VanillaTypes.ITEM_STACK;
    }
}
