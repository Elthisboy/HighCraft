package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * Prueba en el juego de 1.21.1 (solo desarrollo), la misma para los dos loaders.
 * En 1.21.1 Fabric no tiene client gametest, asi que cada loader llama a
 * {@link #tick} desde su evento de tick de cliente.
 *
 * <p>Abre (o crea, plano y en creativo) el mundo {@link #WORLD}, corre
 * {@link HighCraftChecks}, saca capturas, escribe highcraft_gametest.txt y
 * cierra el juego.
 */
public final class ClientTestScript {

    public static final String WORLD = "HighCraftTest";

    private static final int SHOWCASE = 400;

    private final String prefix;
    private final Predicate<String> modLoaded;
    private final List<String> results = new CopyOnWriteArrayList<>();
    private int ticks = -1;
    private int waiting;
    private int failures;
    private boolean opened;
    /** Solo con -Pshowcase: la galeria para CurseForge en vez de las comprobaciones. */
    private final Showcase showcase = Showcase.enabled() ? new Showcase() : null;

    public ClientTestScript(String prefix, Predicate<String> modLoaded) {
        this.prefix = prefix;
        this.modLoaded = modLoaded;
    }

    public void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            if (!opened && mc.screen instanceof TitleScreen) {
                opened = true;
                openOrCreate(mc);
            }
            if (++waiting % 100 == 0) {
                String name = mc.screen == null ? "none" : mc.screen.getClass().getName();
                HighCraft.LOGGER.info("[highcraft-test] waiting for world, screen={}", name);
                if (waiting >= 3600) {
                    check("game reaches the world", false, name);
                    finish(mc);
                }
            }
            return;
        }
        ticks++;
        MinecraftServer server = mc.getSingleplayerServer();
        if (showcase != null) {
            if (showcase.tick(mc, server, ticks)) {
                finish(mc);
            }
            return;
        }
        switch (ticks) {
            case 60 -> server.execute(() -> {
                for (String command : List.of("time set noon", "gamerule doDaylightCycle false",
                        "weather clear", "gamemode creative @a")) {
                    run(server, command);
                }
                HighCraftChecks.buildScene(server);
                HighCraftChecks.run(server, this::check);
                run(server, "fill 6 104 -6 9 104 -4 minecraft:barrier");
                run(server, "tp @p 7.5 105 -5 0 40");
                for (String item : List.of("weed_joint", "wood_pipe[highcraft:loaded_tier=3]", "premium_joint",
                        "cannabis_seed", "legendary_cannabis_brownie", "drying_rack", "bong", "rolling_table", "grow_lamp")) {
                    run(server, "give @p highcraft:" + item);
                }
            });
            case 100 -> look(mc, 0F, 40F);
            case 260 -> shot(mc, "scene");
            case 270 -> server.execute(() -> {
                run(server, "time set midnight");
                run(server, "effect give @p highcraft:high 60 1");
            });
            case 320 -> shot(mc, "night_high");
            case 325 -> server.execute(() -> {
                run(server, "effect clear @p");
                // Al lado del secadero: si no, el menu se cierra solo por distancia.
                run(server, "tp @p 14.5 100 -1.5 0 60");
            });
            case 330 -> server.execute(() -> HighCraftChecks.openDryingRack(server));
            case 350 -> shot(mc, "drying_rack");
            case 352 -> {
                check("drying rack screen opens on the client",
                        mc.screen instanceof com.elthisboy.highcraft.client.DryingRackScreen, String.valueOf(mc.screen));
                mc.player.closeContainer();
                List<String> missing = HighCraftChecks.missingSounds(mc);
                check("every mod sound resolves on the client", missing.isEmpty(), missing.toString());
                String screen = HighCraftChecks.configScreenProblem(mc);
                check("config screen opens", screen == null, String.valueOf(screen));
                List<String> integrations = HighCraftChecks.missingIntegrations(modLoaded);
                check("every installed integration is active", integrations.isEmpty(), integrations.toString());
                boolean fd = modLoaded.test("farmersdelight");
                server.execute(() -> check("Farmer's Delight recipes follow the mod (loaded " + fd + ")",
                        HighCraftChecks.farmersDelightRecipesMatch(server, fd), "cannabis_butter"));
                boolean create = modLoaded.test("create");
                boolean patchouli = modLoaded.test("patchouli");
                server.execute(() -> {
                    check("Create recipes follow the mod (loaded " + create + ")",
                            HighCraftChecks.compatRecipeIs(server, "compat/create/cannabis_butter",
                                    create ? "create:mixing" : null), "cannabis_butter");
                    check("Patchouli book recipe follows the mod (loaded " + patchouli + ")",
                            HighCraftChecks.compatRecipeIs(server, "compat/patchouli/guide_book",
                                    patchouli ? "minecraft:crafting_shapeless" : null), "guide_book");
                });
                if (patchouli) {
                    String book = HighCraftChecks.guideBookProblem();
                    check("guide book loads every category and entry", book == null, String.valueOf(book));
                }
            }
            case 356 -> {
                if (modLoaded.test("patchouli")) {
                    HighCraftChecks.openGuideBook("processing/drying_rack");
                }
            }
            case 380 -> {
                if (modLoaded.test("patchouli")) {
                    check("guide book opens", mc.screen != null, String.valueOf(mc.screen));
                    shot(mc, "guide_book");
                    mc.setScreen(null);
                }
            }
            case SHOWCASE -> server.execute(() -> {
                // Muestra: todos los bloques en fila, de dia y sin HUD.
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
                    run(server, command);
                }
                server.getPlayerList().getPlayers().forEach(player -> {
                    player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                });
            });
            case SHOWCASE + 5 -> {
                mc.options.hideGui = true;
                look(mc, 180F, 12F);
            }
            case SHOWCASE + 200 -> shot(mc, "showcase");
            case SHOWCASE + 205 -> server.execute(() -> run(server, "tp @p 44.5 101.6 47.6 180 22"));
            case SHOWCASE + 210 -> look(mc, 180F, 22F);
            case SHOWCASE + 230 -> shot(mc, "showcase_left");
            case SHOWCASE + 235 -> server.execute(() -> run(server, "tp @p 52.5 101.4 45.6 180 38"));
            case SHOWCASE + 240 -> look(mc, 180F, 38F);
            case SHOWCASE + 260 -> shot(mc, "showcase_tray");
            case SHOWCASE + 265 -> {
                mc.options.hideGui = false;
                finish(mc);
            }
            default -> { }
        }
    }

    /** Mundo plano en creativo; si ya existe, se reutiliza. */
    private static void openOrCreate(Minecraft mc) {
        if (mc.getLevelSource().levelExists(WORLD)) {
            mc.createWorldOpenFlows().openWorld(WORLD, () -> { });
            return;
        }
        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                rules, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0L, false, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                new TitleScreen());
    }

    private static void look(Minecraft mc, float yaw, float pitch) {
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
    }

    private void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "highcraft_" + prefix + name + ".png", mc.getMainRenderTarget(), msg -> { });
    }

    private void finish(Minecraft mc) {
        try {
            Files.write(Path.of("highcraft_gametest.txt"), results);
        } catch (java.io.IOException e) {
            HighCraft.LOGGER.error("could not write test results", e);
        }
        HighCraft.LOGGER.info("[highcraft-test] DONE {} failure(s)", failures);
        mc.stop();
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private void check(String name, boolean ok, String detail) {
        if (!ok) {
            failures++;
        }
        results.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        HighCraft.LOGGER.info("[highcraft-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }
}
