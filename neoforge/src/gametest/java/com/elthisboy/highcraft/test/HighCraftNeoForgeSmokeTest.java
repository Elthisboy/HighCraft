package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.Mc;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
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
                Screen screen = Mc.screen(mc);
                String name = screen == null ? "none" : screen.getClass().getName() + " " + screen.getTitle().getString();
                HighCraft.LOGGER.info("[highcraft-test] waiting for world, screen={}", name);
                // El mundo de prueba viene de una version anterior: acepta la copia de seguridad
                if (screen != null && (name.contains("BackupConfirmScreen") || name.contains("Upgrad"))) {
                    pressFirstButton(screen);
                    return;
                }
                // Solo avisos (de otros mods, por ejemplo Jade con logoFile): se registran y se sigue
                if (screen != null && name.contains("LoadingErrorScreen") && continueAfterWarnings(screen)) {
                    return;
                }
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
            case 260 -> Screenshot.grab(mc.gameDirectory, "highcraft_neoforge_scene.png", Mc.mainRenderTarget(mc), 1, msg -> { });
            case 270 -> server.execute(() -> {
                run(server, "time set midnight");
                run(server, "effect give @p highcraft:high 60 1");
            });
            case 320 -> Screenshot.grab(mc.gameDirectory, "highcraft_neoforge_night_high.png", Mc.mainRenderTarget(mc), 1, msg -> { });
            case 325 -> server.execute(() -> {
                run(server, "effect clear @p");
                run(server, "tp @p 14.5 100 -1.5 0 60");
            });
            case 330 -> server.execute(() -> HighCraftChecks.openDryingRack(server));
            case 345 -> {
                check("drying rack screen opens on the client",
                        Mc.screen(mc) instanceof com.elthisboy.highcraft.client.DryingRackScreen, String.valueOf(Mc.screen(mc)));
                mc.player.closeContainer();
                List<String> missing = HighCraftChecks.missingSounds(mc);
                check("every mod sound resolves on the client", missing.isEmpty(), missing.toString());
                String screen = HighCraftChecks.configScreenProblem(mc);
                check("config screen opens", screen == null, String.valueOf(screen));
                List<String> integrations = HighCraftChecks.missingIntegrations(net.neoforged.fml.ModList.get()::isLoaded);
                check("every installed integration is active", integrations.isEmpty(), integrations.toString());
                boolean fd = net.neoforged.fml.ModList.get().isLoaded("farmersdelight");
                check("Farmer's Delight recipes follow the mod (loaded " + fd + ")",
                        HighCraftChecks.farmersDelightRecipesMatch(server, fd), "cannabis_butter");
                boolean patchouli = net.neoforged.fml.ModList.get().isLoaded("patchouli");
                check("Patchouli book recipe follows the mod (loaded " + patchouli + ")",
                        HighCraftChecks.compatRecipeIs(server, "compat/patchouli/guide_book",
                                patchouli ? "minecraft:crafting_shapeless" : null), "guide_book");
                if (patchouli) {
                    String book = HighCraftChecks.guideBookProblem();
                    check("guide book loads every category and entry", book == null, String.valueOf(book));
                }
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

    /** Pulsa el primer boton que no sea cancelar o volver. */
    private static void pressFirstButton(Screen screen) {
        for (var child : screen.children()) {
            if (!(child instanceof AbstractButton button)) {
                continue;
            }
            String text = button.getMessage().getString().toLowerCase(Locale.ROOT);
            if (text.contains("cancel") || text.contains("back")) {
                continue;
            }
            for (Method m : AbstractButton.class.getMethods()) {
                if (!m.getName().equals("onPress")) {
                    continue;
                }
                try {
                    m.invoke(button, new Object[m.getParameterCount()]);
                    HighCraft.LOGGER.info("[highcraft-test] pressed '{}' on {}", text, screen.getClass().getSimpleName());
                    return;
                } catch (ReflectiveOperationException e) {
                    HighCraft.LOGGER.warn("[highcraft-test] could not press '{}'", text, e);
                }
            }
        }
    }

    /**
     * Pantalla de carga de NeoForge con solo avisos: comprueba que ninguno sea de
     * HighCraft y sigue. Con errores devuelve false y la prueba falla.
     */
    private static boolean continueAfterWarnings(Screen screen) {
        try {
            List<?> errors = (List<?>) field(screen, "modLoadErrors");
            List<?> warnings = (List<?>) field(screen, "modLoadWarnings");
            if (!errors.isEmpty()) {
                return false;
            }
            boolean ours = false;
            for (Object issue : warnings) {
                String text = String.valueOf(field(issue, "text") instanceof Component c ? c.getString() : issue);
                HighCraft.LOGGER.info("[highcraft-test] loading warning: {}", text.replace('\n', ' '));
                ours |= text.toLowerCase(Locale.ROOT).contains(HighCraft.MOD_ID);
            }
            check("no loading warnings from HighCraft", !ours, warnings.size() + " warning(s) from other mods");
            ((Runnable) field(screen, "nextScreenTask")).run();
            return true;
        } catch (ReflectiveOperationException | ClassCastException e) {
            HighCraft.LOGGER.warn("[highcraft-test] could not read the loading screen", e);
            return false;
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        Field f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(owner);
    }

    private static void check(String name, boolean ok, String detail) {
        if (!ok) {
            failures++;
        }
        RESULTS.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        HighCraft.LOGGER.info("[highcraft-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }
}
