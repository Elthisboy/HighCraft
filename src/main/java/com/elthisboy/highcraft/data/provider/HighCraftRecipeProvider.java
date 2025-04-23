package com.elthisboy.highcraft.data.provider;

import com.elthisboy.highcraft.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HighCraftRecipeProvider extends FabricRecipeProvider {
    public HighCraftRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void generate(RecipeExporter recipeExporter) {

        ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, ItemInit.WEED_JOINT,2)
                .input('P', Items.PAPER)
                .input('W', ItemInit.DRIED_MARIJUANA)
                .pattern("PPP")
                .pattern("WWW")
                .pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.PAPER), conditionsFromItem(Items.QUARTZ))
                .offerTo(recipeExporter);

        offerSmelting(recipeExporter,
                List.of(ItemInit.MARIJAUNA_LEAVES),              // Entrada(s)
                RecipeCategory.MISC,                             // Categoría
                ItemInit.DRIED_MARIJUANA,                        // Resultado
                0.35f,                                           // Experiencia
                200,                                             // Tiempo de cocción en ticks
                "dried_marijuana"                                // Nombre base del archivo JSON
        );
        //
    }
}
