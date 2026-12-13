package com.elthisboy.highcraft.compat.rei;

import com.elthisboy.highcraft.compat.CannabisProcess;
import com.elthisboy.highcraft.registry.ModItems;
import java.util.List;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Integracion con REI, igual que la de JEI: los procesos del mod en su propia
 * categoria, el secadero como estacion de la fundicion y paginas de informacion
 * para el bong y el filtro. Opcional: en Fabric se declara como entrypoint
 * {@code rei_client}; en NeoForge, la subclase anotada del modulo neoforge.
 */
public class HighCraftReiPlugin implements REIClientPlugin {

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new CannabisProcessCategory());
        registry.addWorkstations(CannabisProcessCategory.ID,
                EntryStacks.of(ModItems.DRYING_RACK.get()),
                EntryStacks.of(ModItems.CURING_BARREL.get()),
                EntryStacks.of(ModItems.ROLLING_TABLE.get()),
                EntryStacks.of(Items.CAULDRON));
        registry.addWorkstations(BuiltinPlugin.SMELTING, EntryStacks.of(ModItems.DRYING_RACK.get()));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (CannabisProcess process : CannabisProcess.all()) {
            registry.add(new CannabisProcessDisplay(process));
        }
        info(CannabisProcess.bongIcon(), CannabisProcess.bongInfo());
        info(CannabisProcess.filterIcon(), CannabisProcess.filterInfo());
        com.elthisboy.highcraft.compat.Integrations.mark("rei");
    }

    private static void info(ItemStack icon, List<Component> text) {
        BuiltinClientPlugin.getInstance().registerInformation(EntryStacks.of(icon), icon.getHoverName(), lines -> {
            lines.addAll(text);
            return lines;
        });
    }
}
