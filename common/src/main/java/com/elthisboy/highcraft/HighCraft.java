package com.elthisboy.highcraft;

import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.elthisboy.highcraft.registry.ModComponents;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModEffects;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModMenus;
import com.elthisboy.highcraft.registry.ModRegistries;
import com.elthisboy.highcraft.registry.ModSounds;
import com.elthisboy.highcraft.registry.ModVillagers;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada comun del mod.
 *
 * <p>Esta clase no sabe nada de Fabric ni de NeoForge: solo <em>declara</em> el
 * contenido. Cada loader llama a {@link #bootstrap()} y despues vuelca lo que se
 * haya acumulado en {@link ModRegistries} usando su propio mecanismo de registro.
 */
public final class HighCraft {

    public static final String MOD_ID = "highcraft";
    public static final String MOD_NAME = "HighCraft: Mental Journey";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static boolean bootstrapped;

    private HighCraft() {
    }

    /**
     * Fuerza la inicializacion de las clases de contenido para que se llenen los
     * registros diferidos. Es idempotente.
     */
    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;

        // El orden importa: los registros se vuelcan en este mismo orden y hay
        // dependencias (los items necesitan los bloques ya creados, y el tipo de
        // block entity necesita el bloque).
        ModSounds.init();
        ModComponents.init();
        ModEffects.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModMenus.init();
        ModVillagers.init();

        LOGGER.info("{} preparado: {} entradas de registro declaradas.", MOD_NAME, ModRegistries.size());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
