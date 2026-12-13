package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba en el juego de Fabric (solo desarrollo): ./gradlew :fabric:runClientGameTest
 *
 * <p>Crea un mundo, monta la escena de {@link HighCraftChecks}, corre las
 * comprobaciones, saca capturas (bloques y items en la mano) y escribe los
 * resultados en highcraft_gametest.txt. Falla si alguna comprobacion falla.
 */
public class HighCraftClientGameTest implements FabricClientGameTest {

    private final List<String> results = new ArrayList<>();
    private int failures;

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
            ctx.waitTicks(40);
            sp.getServer().runCommand("time set noon");
            sp.getServer().runCommand("gamerule advance_time false");
            sp.getServer().runCommand("weather clear");
            sp.getServer().runCommand("gamemode creative @a");
            sp.getServer().runOnServer(HighCraftChecks::buildScene);
            sp.getServer().runOnServer(server -> HighCraftChecks.run(server, this::check));

            sp.getServer().runCommand("fill 6 104 -6 9 104 -4 minecraft:barrier");
            sp.getServer().runCommand("tp @p 7.5 105 -5 0 40");
            for (String item : List.of("weed_joint", "wood_pipe[highcraft:loaded_tier=3]", "premium_joint",
                    "cannabis_seed", "legendary_cannabis_brownie", "drying_rack", "bong", "rolling_table", "grow_lamp")) {
                sp.getServer().runCommand("give @p highcraft:" + item);
            }
            ctx.waitTicks(20);
            ctx.runOnClient(mc -> {
                mc.player.setYRot(0);
                mc.player.setXRot(40);
            });
            ctx.waitTicks(160); // que se vayan los avisos de logros
            ctx.takeScreenshot("highcraft_scene");

            // De noche: la lampara de cultivo da luz y el efecto tinta la pantalla.
            sp.getServer().runCommand("time set midnight");
            sp.getServer().runCommand("effect give @p highcraft:high 60 1");
            ctx.waitTicks(40);
            ctx.takeScreenshot("highcraft_night_high");

            // La ventana del secadero, con hojas a medio secar y producto abajo.
            sp.getServer().runCommand("effect clear @p");
            // Al lado del secadero: si no, el menu se cierra solo por distancia.
            sp.getServer().runCommand("tp @p 14.5 100 -1.5 0 60");
            ctx.waitTicks(5);
            sp.getServer().runOnServer(HighCraftChecks::openDryingRack);
            ctx.waitTicks(20);
            ctx.runOnClient(mc -> check("drying rack screen opens on the client",
                    com.elthisboy.highcraft.compat.Mc.screen(mc) instanceof com.elthisboy.highcraft.client.DryingRackScreen,
                    String.valueOf(com.elthisboy.highcraft.compat.Mc.screen(mc))));
            ctx.takeScreenshot("highcraft_drying_rack");
            ctx.runOnClient(mc -> mc.player.closeContainer());
            ctx.runOnClient(mc -> {
                List<String> missing = HighCraftChecks.missingSounds(mc);
                check("every mod sound resolves on the client", missing.isEmpty(), missing.toString());
                String screen = HighCraftChecks.configScreenProblem(mc);
                check("config screen opens", screen == null, String.valueOf(screen));
                List<String> integrations = HighCraftChecks.missingIntegrations(
                        net.fabricmc.loader.api.FabricLoader.getInstance()::isModLoaded);
                check("every installed integration is active", integrations.isEmpty(), integrations.toString());
            });
            // Muestra: todos los bloques en fila, de dia y sin HUD, para revisar modelos y texturas.
            for (String command : List.of("time set noon", "weather clear", "effect clear @p",
                    "fill 34 99 36 60 99 56 minecraft:grass_block", "fill 34 100 36 60 108 56 minecraft:air",
                    "setblock 40 100 43 highcraft:bong[filled=true,charge=2]",
                    "setblock 42 100 43 highcraft:drying_rack[drying_stage=2]",
                    "setblock 44 100 43 highcraft:drying_rack[drying_stage=4]",
                    "setblock 46 100 43 highcraft:curing_barrel",
                    "setblock 48 100 43 highcraft:rolling_table[has_paper=true,has_herb=true,herb_tier=2]",
                    "setblock 50 102 43 highcraft:grow_lamp", "setblock 52 102 43 highcraft:grow_lamp[bloom=true]",
                    "setblock 50 99 43 highcraft:rich_soil", "setblock 52 99 43 highcraft:hydroponic_tray[filled=true]",
                    "setblock 50 100 43 highcraft:cannabis_crop[age=4]",
                    "setblock 52 100 43 highcraft:cannabis_crop[age=7,quality=2]",
                    "setblock 54 100 43 highcraft:vaporizer[charge=3,puffs=2]",
                    "tp @p 46.5 101.0 50.5 180 12")) {
                sp.getServer().runCommand(command);
            }
            // Volando, para no caerse fuera de la plataforma (el mundo es plano a y=-60).
            sp.getServer().runOnServer(server -> server.getPlayerList().getPlayers().forEach(player -> {
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            }));
            ctx.waitTicks(5);
            ctx.runOnClient(mc -> {
                com.elthisboy.highcraft.compat.Mc.setHudHidden(mc, true);
                mc.player.setYRot(180);
                mc.player.setXRot(12);
            });
            ctx.waitTicks(200); // que se pase del todo la distorsion del efecto de antes
            ctx.takeScreenshot("highcraft_showcase");
            for (Object[] shot : new Object[][] {{"highcraft_showcase_left", "44.5 101.6 47.6", 22F},
                    {"highcraft_showcase_right", "51.0 101.4 47.2", 0F},
                    {"highcraft_showcase_tray", "52.5 101.4 45.6", 38F}}) {
                sp.getServer().runCommand("tp @p " + shot[1] + " 180 " + shot[2]);
                ctx.waitTicks(5);
                ctx.runOnClient(mc -> {
                    mc.player.setYRot(180);
                    mc.player.setXRot((Float) shot[2]);
                });
                ctx.waitTicks(20);
                ctx.takeScreenshot((String) shot[0]);
            }
            ctx.runOnClient(mc -> com.elthisboy.highcraft.compat.Mc.setHudHidden(mc, false));
            boolean fd = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("farmersdelight");
            sp.getServer().runOnServer(server -> check("Farmer's Delight recipes follow the mod (loaded " + fd + ")",
                    HighCraftChecks.farmersDelightRecipesMatch(server, fd), "cannabis_butter"));
            boolean patchouli = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("patchouli");
            sp.getServer().runOnServer(server -> check("Patchouli book recipe follows the mod (loaded " + patchouli + ")",
                    HighCraftChecks.compatRecipeIs(server, "compat/patchouli/guide_book",
                            patchouli ? "minecraft:crafting_shapeless" : null), "guide_book"));
            if (patchouli) {
                String book = ctx.computeOnClient(mc -> HighCraftChecks.guideBookProblem());
                check("guide book loads every category and entry", book == null, String.valueOf(book));
            }
        }
        writeResults();
        if (failures > 0) {
            throw new AssertionError(failures + " HighCraft check(s) failed, see highcraft_gametest.txt");
        }
    }

    private void check(String name, boolean ok, String detail) {
        if (!ok) {
            failures++;
        }
        results.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        HighCraft.LOGGER.info("[highcraft-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }

    private void writeResults() {
        try {
            Files.write(Path.of("highcraft_gametest.txt"), results);
        } catch (java.io.IOException e) {
            HighCraft.LOGGER.error("could not write test results", e);
        }
    }
}
