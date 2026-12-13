package com.elthisboy.highcraft.fabric.datagen;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModRegistries;
import com.elthisboy.highcraft.registry.RegistryEntry;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.Set;

/** Modelos planos de todos los items. */
public class ModelGen extends FabricModelProvider {

    public ModelGen(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        // Los blockstates y los modelos de bloque se escriben a mano: son formas
        // 3D y multipart a medida. Ver scripts/gen_models.py.
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        Set<Item> handWritten = handWrittenModels();

        for (RegistryEntry<?> entry : ModRegistries.entriesFor(Registries.ITEM)) {
            Item item = (Item) entry.get();
            if (handWritten.contains(item)) {
                continue;
            }
            generators.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    /**
     * Items cuyo modelo no es un sprite plano:
     * <ul>
     *   <li>los porros, que llevan override para cambiar al fumar;</li>
     *   <li>el barril, la mesa y la lampara, que en el inventario ensenhan el
     *       modelo 3D del bloque en vez de una textura de item propia.</li>
     * </ul>
     */
    private static Set<Item> handWrittenModels() {
        Set<Item> items = new HashSet<>();
        for (CannabisTier tier : CannabisTier.values()) {
            items.add(ModItems.joint(tier));
        }
        items.add(ModItems.CURING_BARREL.get());
        items.add(ModItems.ROLLING_TABLE.get());
        items.add(ModItems.GROW_LAMP.get());
        // Igual que la lampara: el item muestra el modelo 3D del bloque.
        items.add(ModItems.VAPORIZER.get());
        items.add(ModItems.HYDROPONIC_TRAY.get());
        items.add(ModItems.RICH_SOIL.get());
        // La pipa cambia de textura segun la calidad que lleve cargada.
        items.add(ModItems.WOOD_PIPE.get());
        return items;
    }
}
