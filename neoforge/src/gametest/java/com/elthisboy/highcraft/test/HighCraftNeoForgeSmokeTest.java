package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Prueba en el juego para NeoForge (solo desarrollo; NeoForge no tiene client
 * gametest como Fabric): ./gradlew :neoforge:runClientTest
 *
 * <p>Entra con quick play al mundo runs/clientTest/saves/HighCraftTest, corre las
 * mismas comprobaciones que Fabric ({@link HighCraftChecks}), saca capturas y
 * cierra el juego. Resultados en highcraft_gametest.txt.
 */
@Mod(value = "highcraft_test", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "highcraft_test", value = Dist.CLIENT)
public final class HighCraftNeoForgeSmokeTest {

    private static final List<String> RESULTS = new CopyOnWriteArrayList<>();
    private static int ticks = -1;
    private static int waiting;
    private static int failures;

    public HighCraftNeoForgeSmokeTest() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            if (++waiting % 100 == 0) {
                String name = mc.screen == null ? "none" : mc.screen.getClass().getName() + " " + mc.screen.getTitle().getString();
                HighCraft.LOGGER.info("[highcraft-test] waiting for world, screen={}", name);
                if (name.contains("LoadingErrorScreen") || waiting >= 2400) {
                    check("game reaches the world", false, name);
                    finish(mc);
                }
            }
            return;
        }
        ticks++;
        MinecraftServer server = mc.getSingleplayerServer();
        switch (ticks) {
            case 60 -> server.execute(() -> {
                run(server, "time set noon");
                run(server, "gamerule advance_time false");
                run(server, "weather clear");
                run(server, "gamemode creative @a");
                HighCraftChecks.buildScene(server);
                HighCraftChecks.run(server, HighCraftNeoForgeSmokeTest::check);
                run(server, "fill 6 104 -6 9 104 -4 minecraft:barrier");
                run(server, "tp @p 7.5 105 -5 0 40");
                for (String item : List.of("weed_joint", "wood_pipe[highcraft:loaded_tier=3]", "premium_joint",
                        "cannabis_seed", "legendary_cannabis_brownie", "drying_rack", "bong", "rolling_table", "grow_lamp")) {
                    run(server, "give @p highcraft:" + item);
                }
            });
            case 100 -> {
                mc.player.setYRot(0);
                mc.player.setXRot(40);
            }
            case 260 -> Screenshot.grab(mc.gameDirectory, "highcraft_neoforge_scene.png", mc.getMainRenderTarget(), 1, msg -> { });
            case 270 -> server.execute(() -> {
                run(server, "time set midnight");
                run(server, "effect give @p highcraft:high 60 1");
            });
            case 320 -> Screenshot.grab(mc.gameDirectory, "highcraft_neoforge_night_high.png", mc.getMainRenderTarget(), 1, msg -> { });
            case 325 -> server.execute(() -> {
                run(server, "effect clear @p");
                run(server, "tp @p 14.5 100 -1.5 0 60");
            });
            case 330 -> server.execute(() -> HighCraftChecks.openDryingRack(server));
            case 345 -> {
                check("drying rack screen opens on the client",
                        mc.screen instanceof com.elthisboy.highcraft.client.DryingRackScreen, String.valueOf(mc.screen));
                mc.player.closeContainer();
                List<String> missing = HighCraftChecks.missingSounds(mc);
                check("every mod sound resolves on the client", missing.isEmpty(), missing.toString());
            }
            case 350 -> finish(mc);
            default -> { }
        }
    }

    private static void finish(Minecraft mc) {
        try {
            Files.write(Path.of("highcraft_gametest.txt"), RESULTS);
        } catch (java.io.IOException e) {
            HighCraft.LOGGER.error("could not write test results", e);
        }
        HighCraft.LOGGER.info("[highcraft-test] DONE {} failure(s)", failures);
        mc.stop();
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static void check(String name, boolean ok, String detail) {
        if (!ok) {
            failures++;
        }
        RESULTS.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        HighCraft.LOGGER.info("[highcraft-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }
}
