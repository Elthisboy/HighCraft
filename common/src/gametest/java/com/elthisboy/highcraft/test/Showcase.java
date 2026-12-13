package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Galeria para CurseForge (solo desarrollo, -Pshowcase): arma escenas en el mundo
 * plano de la prueba, lejos de la zona de las comprobaciones, y saca una captura
 * por escena sin interfaz. Con -Pshowcase el build de Fabric carga Iris + Sodium y
 * el shader del estudio (tools/mods/fabric_shaders, tools/shaderpacks).
 */
final class Showcase {

    /** Una toma: hora, comandos que arman la escena y desde donde mira la camara. */
    record Shot(String name, long time, List<String> build, double x, double y, double z, float yaw, float pitch) {}

    private static final int FIRST_WAIT = 700; // el shader compila y los chunks cargan
    private static final int WAIT = 220;
    private static final int G = 100; // suelo de las escenas (el mundo plano esta mas abajo)
    private static final int Z = 200; // lejos de la zona de las comprobaciones

    private final List<Shot> shots = shots();
    private int index = -1;
    private int next = 80;
    private int buildAt = -1;

    static boolean enabled() {
        return Boolean.getBoolean("highcraft.showcase");
    }

    /** Llamado cada tick con el mundo cargado; true cuando termino. */
    boolean tick(Minecraft mc, MinecraftServer server, int ticks) {
        if (index >= shots.size()) {
            return false; // ya avisamos una vez
        }
        if (ticks == 40) {
            mc.options.hideGui = true;
            server.execute(() -> {
                for (String c : List.of("gamerule doDaylightCycle false", "gamerule doWeatherCycle false",
                        "gamerule doMobSpawning false", "gamerule randomTickSpeed 0", "weather clear",
                        "effect clear @p", "gamemode creative @p")) {
                    run(server, c);
                }
            });
        }
        // se arma dos veces: en un chunk recien cargado la luz aun no existe y los
        // cultivos se rompen al colocar sus vecinos; la segunda vez ya hay luz
        if ((ticks == buildAt || ticks == buildAt + 80) && index >= 0 && index < shots.size()) {
            // la escena se arma con la camara ya ahi: sus chunks estan cargados
            Shot s = shots.get(index);
            boolean again = ticks != buildAt;
            server.execute(() -> {
                run(server, "time set " + s.time());
                // la segunda vez solo se replantan los cultivos (ya hay luz de las lamparas)
                s.build().stream().filter(c -> !again || c.contains("cannabis_crop")).forEach(c -> run(server, c));
                run(server, tp(s));
                run(server, "kill @e[type=item]");
            });
            look(mc, s);
        }
        if (ticks < next) {
            return false;
        }
        if (index >= 0) {
            Shot done = shots.get(index);
            Screenshot.grab(mc.gameDirectory, "highcraft_showcase_" + done.name() + ".png",
                    mc.getMainRenderTarget(), msg -> { });
            HighCraft.LOGGER.info("[highcraft-test] showcase shot {}", done.name());
        }
        index++;
        if (index >= shots.size()) {
            mc.options.hideGui = false;
            return true;
        }
        Shot s = shots.get(index);
        mc.player.getAbilities().flying = true; // no cae mientras la escena se arma
        server.execute(() -> run(server, tp(s)));
        look(mc, s);
        buildAt = ticks + 20;
        next = ticks + (index == 0 ? FIRST_WAIT : WAIT);
        return false;
    }

    private static void look(Minecraft mc, Shot s) {
        mc.player.setYRot(s.yaw());
        mc.player.setXRot(s.pitch());
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private static String tp(Shot s) {
        return String.format(Locale.ROOT, "tp @p %.2f %.2f %.2f %.1f %.1f", s.x(), s.y(), s.z(), s.yaw(), s.pitch());
    }

    private static String set(int x, int y, int z, String state) {
        return "setblock " + x + " " + y + " " + z + " " + state;
    }

    private static String fill(int x1, int y1, int z1, int x2, int y2, int z2, String state) {
        return "fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " " + state;
    }

    private static String crop(int age, int quality, String sex, String strain) {
        return "highcraft:cannabis_crop[age=" + age + ",quality=" + quality + ",sex=" + sex + ",strain=" + strain + "]";
    }

    /** Limpia el aire de la escena y pone el suelo. */
    private static void ground(List<String> l, int x, int z, int w, int d, String floor) {
        l.add(fill(x - 4, G - 2, z - 4, x + w + 4, G - 1, z + d + 4, "minecraft:grass_block"));
        l.add(fill(x - 4, G, z - 4, x + w + 4, G + 12, z + d + 4, "minecraft:air"));
        if (floor != null) {
            l.add(fill(x, G - 1, z, x + w, G - 1, z + d, floor));
        }
    }

    private static List<Shot> shots() {
        List<Shot> out = new ArrayList<>();
        String[] strains = {"indica", "sativa", "hybrid"};

        // 1. Invernadero de dia: hileras de plantas en sustrato abonado bajo lamparas
        List<String> a = new ArrayList<>();
        int ax = 0;
        ground(a, ax, Z, 12, 14, "minecraft:mud_bricks");
        a.add(fill(ax, G, Z, ax + 12, G + 5, Z + 14, "minecraft:glass"));
        a.add(fill(ax + 1, G, Z + 1, ax + 11, G + 4, Z + 13, "minecraft:air"));
        for (int x = ax; x <= ax + 12; x += 4) {
            a.add(fill(x, G, Z, x, G + 5, Z, "minecraft:stripped_oak_log"));
            a.add(fill(x, G, Z + 14, x, G + 5, Z + 14, "minecraft:stripped_oak_log"));
            a.add(fill(x, G + 5, Z, x, G + 5, Z + 14, "minecraft:stripped_oak_log[axis=z]"));
        }
        a.add(fill(ax + 6, G, Z, ax + 6, G + 2, Z, "minecraft:air"));
        for (int row = 0; row < 3; row++) {
            int x = ax + 2 + row * 4;
            a.add(fill(x, G - 1, Z + 2, x + 1, G - 1, Z + 12, "highcraft:rich_soil"));
            for (int z = Z + 2; z <= Z + 12; z++) {
                for (int dx = 0; dx < 2; dx++) {
                    int quality = Math.min(3, Math.max(0, (z - Z - 2) / 3 + row - 1));
                    a.add(set(x + dx, G, z, crop(7, quality, "female", strains[(z + dx) % 3])));
                }
            }
            for (int z = Z + 3; z <= Z + 12; z += 3) {
                a.add(set(x, G + 4, z, "highcraft:grow_lamp"));
            }
        }
        a.add(set(ax + 4, G, Z + 1, "minecraft:potted_fern"));
        out.add(new Shot("greenhouse", 1500, a, ax + 6.5, G + 2.2, Z + 0.8, 0f, 22f));

        // 2. Sala de cultivo cerrada de noche: bandejas hidroponicas bajo lamparas en floracion
        List<String> b = new ArrayList<>();
        int bx = 34; // la sala entera dentro de un chunk (x 32-47)
        ground(b, bx, Z, 12, 12, null);
        b.add(fill(bx, G - 1, Z, bx + 12, G + 5, Z + 12, "minecraft:polished_deepslate"));
        b.add(fill(bx + 1, G, Z + 1, bx + 11, G + 4, Z + 11, "minecraft:air"));
        b.add(fill(bx + 1, G - 1, Z + 1, bx + 11, G - 1, Z + 11, "minecraft:polished_blackstone_bricks"));
        // techo abierto mientras se plantan: un cultivo sin cielo ni luz ya calculada se rompe
        b.add(fill(bx + 1, G + 5, Z + 1, bx + 11, G + 5, Z + 11, "minecraft:air"));
        for (int row = 0; row < 3; row++) {
            int x = bx + 2 + row * 3;
            b.add(fill(x, G - 1, Z + 3, x + 1, G - 1, Z + 10, "highcraft:hydroponic_tray[filled=true]"));
            for (int z = Z + 3; z <= Z + 10; z++) {
                b.add(set(x, G, z, crop(7, 2 + (z % 2), "female", strains[z % 3])));
                b.add(set(x + 1, G, z, crop(6, 2, "female", strains[(z + 1) % 3])));
            }
        }
        b.add(fill(bx + 1, G + 5, Z + 1, bx + 11, G + 5, Z + 11, "minecraft:polished_deepslate"));
        for (int row = 0; row < 3; row++) {
            int x = bx + 2 + row * 3;
            for (int z = Z + 4; z <= Z + 10; z += 3) {
                b.add(set(x, G + 4, z, "highcraft:grow_lamp[bloom=" + (row != 1) + "]"));
                b.add(set(x + 1, G + 4, z, "highcraft:grow_lamp[bloom=" + (row == 1) + "]"));
            }
        }
        out.add(new Shot("grow_room", 18000, b, bx + 6.5, G + 2.6, Z + 1.4, 0f, 26f));

        // 3. Taller al atardecer: secaderos, barriles, mesa de liar, bong y vaporizador
        List<String> c = new ArrayList<>();
        int cx = 80;
        ground(c, cx, Z, 10, 8, "minecraft:spruce_planks");
        c.add(fill(cx, G, Z + 8, cx + 10, G + 4, Z + 8, "minecraft:spruce_log[axis=x]"));
        c.add(fill(cx + 1, G + 1, Z + 8, cx + 9, G + 3, Z + 8, "minecraft:spruce_planks"));
        c.add(fill(cx, G, Z, cx, G + 3, Z + 8, "minecraft:spruce_planks"));
        c.add(fill(cx + 10, G, Z, cx + 10, G + 3, Z + 8, "minecraft:spruce_planks"));
        c.add(fill(cx, G + 1, Z + 2, cx, G + 2, Z + 5, "minecraft:glass_pane[north=true,south=true]"));
        c.add(fill(cx + 10, G + 1, Z + 2, cx + 10, G + 2, Z + 5, "minecraft:glass_pane[north=true,south=true]"));
        c.add(fill(cx, G + 4, Z, cx + 10, G + 4, Z + 8, "minecraft:spruce_slab[type=top]"));
        c.add(fill(cx + 1, G + 4, Z + 1, cx + 9, G + 4, Z + 6, "minecraft:air"));
        for (int x = cx + 1; x <= cx + 9; x += 2) {
            c.add(set(x, G, Z + 7, "highcraft:drying_rack[drying_stage=" + (x % 3 == 0 ? 4 : 2) + "]"));
        }
        c.add(set(cx + 1, G, Z + 5, "highcraft:curing_barrel"));
        c.add(set(cx + 1, G, Z + 4, "highcraft:curing_barrel"));
        c.add(set(cx + 4, G, Z + 4, "highcraft:rolling_table[has_paper=true,has_herb=true,herb_tier=3]"));
        c.add(set(cx + 6, G, Z + 4, "minecraft:spruce_slab[type=top]"));
        c.add(set(cx + 6, G + 1, Z + 4, "highcraft:bong[filled=true,charge=3]"));
        c.add(set(cx + 7, G, Z + 4, "minecraft:spruce_slab[type=top]"));
        c.add(set(cx + 7, G + 1, Z + 4, "highcraft:vaporizer[charge=4,puffs=3]"));
        c.add(set(cx + 9, G, Z + 5, "minecraft:barrel[facing=up]"));
        c.add(set(cx + 9, G + 1, Z + 5, "minecraft:lantern"));
        c.add(set(cx + 3, G + 3, Z + 6, "minecraft:lantern[hanging=true]"));
        c.add(set(cx + 7, G + 3, Z + 6, "minecraft:lantern[hanging=true]"));
        out.add(new Shot("workshop", 12300, c, cx + 5.5, G + 1.6, Z + 1.8, 0f, 26f));

        // 4. Campo al atardecer, desde la altura de las plantas
        List<String> d = new ArrayList<>();
        int dx = 120;
        ground(d, dx, Z, 16, 16, null);
        for (int x = dx; x <= dx + 16; x++) {
            for (int z = Z; z <= Z + 16; z++) {
                if (x % 5 == 0) {
                    d.add(set(x, G - 1, z, "minecraft:water"));
                    continue;
                }
                d.add(set(x, G - 1, z, "minecraft:farmland[moisture=7]"));
                int age = Math.min(7, 3 + Math.floorMod(x * 7 + z * 3, 5));
                String sex = Math.floorMod(x + z * 5, 11) == 0 ? "male" : "female";
                d.add(set(x, G, z, crop(age, Math.floorMod(x + z, 4) == 0 ? 1 : 0, sex, strains[Math.floorMod(x * z, 3)])));
            }
        }
        d.add(set(dx + 8, G, Z - 2, "highcraft:drying_rack[drying_stage=2]"));
        out.add(new Shot("field", 11800, d, dx + 8.5, G + 1.6, Z - 3.0, 0f, 12f));

        // 5. Genetica de cerca: macho, hembra, polinizada y las cuatro calidades
        List<String> e = new ArrayList<>();
        int ex = 160;
        ground(e, ex, Z, 10, 4, "minecraft:moss_block");
        String[][] row = {{"male", "0"}, {"female", "0"}, {"pollinated", "0"}, {"female", "1"},
                {"female", "2"}, {"female", "3"}};
        for (int i = 0; i < row.length; i++) {
            int x = ex + 1 + i * 2;
            e.add(set(x, G - 1, Z + 2, i < 3 ? "highcraft:rich_soil" : "highcraft:hydroponic_tray[filled=true]"));
            e.add(set(x, G, Z + 2, crop(7, Integer.parseInt(row[i][1]), row[i][0], strains[i % 3])));
            e.add(set(x, G + 3, Z + 2, "highcraft:grow_lamp[bloom=true]"));
        }
        out.add(new Shot("genetics", 6000, e, ex + 6.5, G + 1.4, Z - 2.2, 0f, 10f));

        // -Dhighcraft.showcase.scenes=a,b deja solo esas escenas
        String only = System.getProperty("highcraft.showcase.scenes", "");
        if (!only.isBlank()) {
            List<String> keep = List.of(only.split(","));
            out.removeIf(s -> !keep.contains(s.name()));
        }
        return out;
    }
}
