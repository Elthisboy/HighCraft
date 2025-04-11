package com.elthisboy.highcraft;
import com.elthisboy.highcraft.data.provider.*;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class HighCraftDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(HighCraftProvider::new);
        pack.addProvider(HighCraftLanguageProvider::new);
        pack.addProvider(HighCraftBlockTableProvider::new);
        pack.addProvider(HighCraftBlockTagProvider::new);
        pack.addProvider(HighCraftRecipeProvider::new);
        pack.addProvider(HighCraftItemTagProvider::new);
        pack.addProvider(HighCraftTagProvider::new);
    }
}
