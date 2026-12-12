package com.elthisboy.highcraft.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Datagen del mod. Vive solo en el modulo de Fabric y escribe directamente en
 * {@code common/src/main/resources}, asi que NeoForge se aprovecha del resultado
 * sin duplicar nada (ver {@code outputDirectory} en build.gradle).
 *
 * <p>Genera recetas, loot tables y el idioma en_us. Los modelos y las
 * definiciones de item ({@code items/*.json}) salen de
 * {@code scripts/gen_item_definitions.py}. Lo que
 * <b>no</b> genera, a proposito, son los blockstates y los modelos de bloque:
 * son formas 3D y multipart hechos a medida, donde el datagen complica mas de lo
 * que ahorra. Esos se generan con {@code scripts/gen_models.py}.
 *
 * <p>Se ejecuta con {@code gradlew :fabric:runDatagen}.
 */
public class HighCraftDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(RecipeGen::new);
        pack.addProvider(LootTableGen::new);
        pack.addProvider(LanguageGen::new);
    }
}
