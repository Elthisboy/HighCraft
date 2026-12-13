package com.elthisboy.highcraft.data;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

/**
 * Fachada comoda sobre {@link ToleranceData} para no tener que sacar el
 * {@link ServerLevel} en cada sitio.
 */
public final class ToleranceManager {

    private ToleranceManager() {
    }

    public static int get(Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return 0;
        }
        return ToleranceData.get(level).getTolerance(player.getUUID(), level.getGameTime());
    }

    public static void increment(Player player) {
        increment(player, 1);
    }

    public static void increment(Player player, int amount) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        ToleranceData.get(level).increment(player.getUUID(), level.getGameTime(), amount);
    }
}
