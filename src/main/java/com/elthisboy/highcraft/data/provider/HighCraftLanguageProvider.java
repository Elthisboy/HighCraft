package com.elthisboy.highcraft.data.provider;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.init.ItemGroupInit;

import com.elthisboy.highcraft.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class HighCraftLanguageProvider extends FabricLanguageProvider {
    public HighCraftLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput,"en_us", registryLookup);
    }

    private static void addText(@NotNull TranslationBuilder builder, @NotNull Text text, @NotNull String value){
        if(text.getContent() instanceof TranslatableTextContent translatableTextContent){
            builder.add(translatableTextContent.getKey(), value);
        }else{
            HighCraft.LOGGER.warn("Failded to add translation for text {}", text.getString());
        }
    }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, TranslationBuilder translationBuilder) {
        addText(translationBuilder, ItemGroupInit.HICRAFT_TEXT, "HighCraft: Mental Journey");

        //.................................................ITEMS................................................

        translationBuilder.add(ItemInit.CANNABIS_SEED, "Cannabis Seed");
        translationBuilder.add(ItemInit.MARIJAUNA_LEAVES, "Marijuana Leaves");
        translationBuilder.add(ItemInit.DRIED_MARIJUANA, "Dried Marijuana");
        translationBuilder.add(ItemInit.WEED_JOINT, "Weed Joint");

        translationBuilder.add(ItemInit.COCA_SEED, "Coca Seed");
        translationBuilder.add(ItemInit.COCA_LEAVES, "Coca Leaves");
        translationBuilder.add(ItemInit.COCA_PASTE, "Coca paste");
        translationBuilder.add(ItemInit.UNREFINED_COCA, "Unrefined Coca");
        translationBuilder.add(ItemInit.COCA, "Coca");




    }
}
