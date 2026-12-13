package com.elthisboy.highcraft.compat.emi;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.CannabisProcess;
import com.elthisboy.highcraft.registry.ModItems;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Integracion con EMI. Misma informacion que la de JEI: los procesos del mod que
 * no son recetas de vanilla, mas el secadero como estacion de la fundicion.
 *
 * <p>NeoForge la encuentra por la anotacion; Fabric, por el entrypoint
 * {@code emi} de {@code fabric.mod.json}.
 */
@EmiEntrypoint
public class HighCraftEmiPlugin implements EmiPlugin {

    public static final EmiRecipeCategory PROCESS_CATEGORY = new EmiRecipeCategory(
            HighCraft.id("process"),
            EmiStack.of(new ItemStack(net.minecraft.world.level.block.Blocks.DRIED_KELP_BLOCK)));

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(PROCESS_CATEGORY);

        // Bloques donde se hace cada paso.
        registry.addWorkstation(PROCESS_CATEGORY, EmiStack.of(ModItems.DRYING_RACK.get()));
        registry.addWorkstation(PROCESS_CATEGORY, EmiStack.of(ModItems.CURING_BARREL.get()));
        registry.addWorkstation(PROCESS_CATEGORY, EmiStack.of(ModItems.ROLLING_TABLE.get()));
        registry.addWorkstation(PROCESS_CATEGORY, EmiStack.of(Items.CAULDRON));

        for (CannabisProcess process : CannabisProcess.all()) {
            registry.addRecipe(new CannabisProcessEmiRecipe(process));
        }

        // El secadero tambien vale para las recetas de fundicion del horno.
        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(ModItems.DRYING_RACK.get()));

        // Cosas que no producen items: se explican con texto.
        registry.addRecipe(new EmiInfoRecipe(
                List.of(EmiStack.of(CannabisProcess.bongIcon())),
                CannabisProcess.bongInfo(),
                HighCraft.id("/info/bong")));
        registry.addRecipe(new EmiInfoRecipe(
                List.of(EmiStack.of(CannabisProcess.filterIcon())),
                CannabisProcess.filterInfo(),
                HighCraft.id("/info/filter")));
    }
}
