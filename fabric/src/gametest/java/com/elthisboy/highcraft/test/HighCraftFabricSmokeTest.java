package com.elthisboy.highcraft.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Prueba en el juego para Fabric 1.21.1 (solo desarrollo): ./gradlew :fabric:runClientTest
 * En 1.21.1 no hay client gametest de Fabric: la secuencia de {@link ClientTestScript}
 * va por el tick del cliente, igual que en NeoForge.
 */
public final class HighCraftFabricSmokeTest implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTestScript script = new ClientTestScript("", FabricLoader.getInstance()::isModLoaded);
        ClientTickEvents.END_CLIENT_TICK.register(script::tick);
    }
}
