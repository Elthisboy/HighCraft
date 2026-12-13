package com.elthisboy.highcraft.compat.jei;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.CannabisProcess;
import com.elthisboy.highcraft.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Integracion con JEI. Es opcional: si JEI no esta, esta clase no se carga.
 *
 * <p>Ensena los procesos del mod que no son recetas de vanilla (secadero, barril,
 * caldero y mesa de liar) en una categoria propia, y ademas apunta el secadero
 * como estacion de la fundicion, porque hace las mismas recetas que el horno.
 */
@JeiPlugin
public class HighCraftJeiPlugin implements IModPlugin {

    private static final ResourceLocation ID = HighCraft.id("jei");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        com.elthisboy.highcraft.compat.Integrations.mark("jei");
        registration.addRecipeCategories(
                new CannabisProcessCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CannabisProcessCategory.TYPE, CannabisProcess.all());

        // El bong y el filtro no producen ningun item, asi que se explican con
        // una pagina de texto en vez de con una receta.
        registration.addIngredientInfo(CannabisProcess.bongIcon(), CannabisProcessCategory.itemType(),
                CannabisProcess.bongInfo().toArray(Component[]::new));
        registration.addIngredientInfo(CannabisProcess.filterIcon(), CannabisProcessCategory.itemType(),
                CannabisProcess.filterInfo().toArray(Component[]::new));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.DRYING_RACK.get()), RecipeTypes.SMELTING);

        registration.addRecipeCatalyst(new ItemStack(ModItems.DRYING_RACK.get()), CannabisProcessCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.CURING_BARREL.get()), CannabisProcessCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.ROLLING_TABLE.get()), CannabisProcessCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(net.minecraft.world.item.Items.CAULDRON),
                CannabisProcessCategory.TYPE);
    }
}
