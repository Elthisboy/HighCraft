package com.elthisboy.highcraft.compat;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.concurrent.CompletableFuture;

/** FabricRecipeProvider con la entrada de la version 26.2 (registros + RecipeOutput). */
public abstract class CompatRecipeProvider extends FabricRecipeProvider {

    protected CompatRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    /** Crea el RecipeProvider de vanilla que escribe las recetas. */
    protected abstract RecipeProvider recipes(Context context);

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return recipes(new Context(registries, output));
    }

    /** Lo que pide el constructor de RecipeProvider en esta version. */
    public record Context(HolderLookup.Provider registries, RecipeOutput output) {
    }

    /** Base de las recetas: hereda los helpers de vanilla (shaped, has...). */
    public abstract static class Recipes extends RecipeProvider {
        protected Recipes(Context context) {
            super(context.registries(), context.output());
        }
    }
}
