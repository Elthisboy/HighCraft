package com.elthisboy.highcraft.test;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Prueba en el juego para NeoForge (solo desarrollo): ./gradlew :neoforge:runClientTest
 * La secuencia esta en {@link ClientTestScript}, compartida con Fabric.
 */
@Mod(value = "highcraft_test", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "highcraft_test", value = Dist.CLIENT)
public final class HighCraftNeoForgeSmokeTest {

    private static final ClientTestScript SCRIPT = new ClientTestScript("neoforge_", ModList.get()::isLoaded);

    public HighCraftNeoForgeSmokeTest() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        SCRIPT.tick(Minecraft.getInstance());
    }
}
