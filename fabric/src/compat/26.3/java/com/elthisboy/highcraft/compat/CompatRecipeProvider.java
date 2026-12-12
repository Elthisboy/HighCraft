package com.elthisboy.highcraft.compat;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;

import java.util.concurrent.CompletableFuture;

/** FabricRecipeProvider con la entrada de la version 26.3 (recetas y logros como BootstrapContext). */
public abstract class CompatRecipeProvider extends FabricRecipeProvider {

    protected CompatRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    /** Crea el RecipeProvider de vanilla que escribe las recetas. */
    protected abstract RecipeProvider recipes(Context context);

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
            BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return recipes(new Context(recipes, advancements));
    }

    /** Lo que pide el constructor de RecipeProvider en esta version. */
    public record Context(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
    }

    /** Base de las recetas: hereda los helpers de vanilla (shaped, has...). */
    public abstract static class Recipes extends RecipeProvider {
        protected Recipes(Context context) {
            super(context.recipes(), context.advancements());
        }
    }
}
