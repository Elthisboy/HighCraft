package com.elthisboy.highcraft.data.provider;

import com.elthisboy.highcraft.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.Models;

public class HighCraftProvider extends FabricModelProvider {
    public HighCraftProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {

    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {

        itemModelGenerator.register(ItemInit.CANNABIS_SEED, Models.GENERATED);
        itemModelGenerator.register(ItemInit.MARIJAUNA_LEAVES, Models.GENERATED);
        itemModelGenerator.register(ItemInit.DRIED_MARIJUANA, Models.GENERATED);

        //coca

        itemModelGenerator.register(ItemInit.COCA_SEED, Models.GENERATED);
        itemModelGenerator.register(ItemInit.COCA_LEAVES, Models.GENERATED);
        itemModelGenerator.register(ItemInit.COCA_PASTE, Models.GENERATED);
        itemModelGenerator.register(ItemInit.UNREFINED_COCA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.COCA, Models.GENERATED);


    }
}
