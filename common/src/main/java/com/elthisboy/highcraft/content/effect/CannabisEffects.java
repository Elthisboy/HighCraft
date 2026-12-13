package com.elthisboy.highcraft.content.effect;

import com.elthisboy.highcraft.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.data.ToleranceManager;
import com.elthisboy.highcraft.registry.ModEffects;
import com.elthisboy.highcraft.util.ServerScheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * Punto unico donde se decide "que le pasa al jugador cuando consume cannabis".
 *
 * <p>Antes esta logica estaba duplicada en el item fumable, el comestible y el
 * bong. Ahora todos llaman a {@link #applyHigh}.
 */
public final class CannabisEffects {

    private CannabisEffects() {
    }

    /**
     * Aplica el colocon completo: efecto principal, efectos secundarios segun la
     * calidad, penalizacion por abuso, subida de tolerancia y bajon programado.
     * Solo hace algo en el lado servidor.
     *
     * @param baseDuration duracion en ticks antes de aplicar la tolerancia
     */
    public static void applyHigh(Player player, CannabisTier tier, int baseDuration) {
        applyHigh(player, tier, baseDuration, false);
    }

    /**
     * @param filtered si se ha usado un filtro: colocon mas corto pero con los
     *                 efectos negativos muy suavizados
     */
    public static void applyHigh(Player player, CannabisTier tier, int baseDuration, boolean filtered) {
        applyHigh(player, tier, baseDuration, filtered, 1);
    }

    /**
     * @param toleranceGain puntos de tolerancia que suma (el bong suma mas)
     */
    public static void applyHigh(Player player, CannabisTier tier, int baseDuration, boolean filtered,
                                 int toleranceGain) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        HighCraftConfig config = HighCraftConfig.get();

        int tolerance = ToleranceManager.get(player);
        int duration = highDuration(baseDuration, tolerance, filtered, config);

        // Solo suena al empezar, no al alargar un colocon que ya estaba.
        if (!player.hasEffect(ModEffects.HIGH.holder())) {
            level.playSound(null, player.blockPosition(), ModSounds.HIGH_ONSET.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
        }
        player.addEffect(new MobEffectInstance(
                ModEffects.HIGH.holder(), duration, tier.amplifier(), false, true, true));

        applySideEffects(player, tier, filtered);

        if (tolerance >= config.heavyToleranceThreshold) {
            applyAbuseEffects(player, tier, tolerance - config.heavyToleranceThreshold + 1);
        }

        ToleranceManager.increment(player, toleranceGain);
        announceTolerance(player, config);
        scheduleComedown(level.getServer(), player, tier, duration, config);
    }

    /**
     * Duracion del colocon: la base menos un porcentaje por punto de tolerancia, y
     * un cuarto menos con filtro. Nunca baja de {@code minHighDuration}.
     */
    public static int highDuration(int baseDuration, int tolerance, boolean filtered, HighCraftConfig config) {
        int percent = Math.min(90, Math.max(0, tolerance) * config.tolerancePercentPerPoint);
        double duration = baseDuration * (100 - percent) / 100.0D;
        if (filtered) {
            duration *= config.filterDurationFactor;
        }
        return Math.max(config.minHighDuration, (int) duration);
    }

    /**
     * Efectos vanilla que acompanan al colocon. Los positivos escalan con la
     * calidad y los negativos se suavizan.
     */
    private static void applySideEffects(Player player, CannabisTier tier, boolean filtered) {
        int amplifier = tier.amplifier();
        double downside = filtered ? HighCraftConfig.get().filterDownsideFactor : 1.0D;

        // Positivos: mejoran con la calidad. El filtro no los toca.
        add(player, MobEffects.NIGHT_VISION, 600 + amplifier * 200, 0);
        // Salto II como mucho: con III se salta un bloque y medio y rompe el parkour.
        add(player, MobEffects.JUMP, 300 + amplifier * 100, Math.min(amplifier, 1));
        add(player, MobEffects.SLOW_FALLING, 400 + amplifier * 100, 0);

        // Negativos: se alivian con la calidad y, si lo usas, con el filtro.
        add(player, MobEffects.CONFUSION, scale(600 - amplifier * 150, downside), 0);
        add(player, MobEffects.MOVEMENT_SLOWDOWN, scale(400 - amplifier * 100, downside), 1);
        add(player, MobEffects.HUNGER, scale(600 - amplifier * 150, downside), 1);
        add(player, MobEffects.WEAKNESS, scale(300 - amplifier * 80, downside), 0);
        add(player, MobEffects.DIG_SLOWDOWN, scale(300 - amplifier * 80, downside), 0);

        // Golpe inicial. Con filtro no hay: para eso esta. Sin veneno: quitaba vida en
        // cada calada, y fumar con poca vida no deberia poder matarte de un susto.
        if (!filtered) {
            add(player, MobEffects.BLINDNESS, 10, 0);
            add(player, MobEffects.LEVITATION, 10, 0);
        }
    }

    private static int scale(int duration, double factor) {
        return (int) (duration * factor);
    }

    /**
     * Castigo por fumar demasiado seguido: aparte de acortarse el colocon, la
     * cabeza empieza a pasar factura. Escala con lo pasado que estes del umbral.
     */
    private static void applyAbuseEffects(Player player, CannabisTier tier, int excess) {
        int severity = Math.min(excess, 3);
        add(player, MobEffects.CONFUSION, 300 * severity, 0);
        add(player, MobEffects.WEAKNESS, 200 * severity, 1);
        add(player, MobEffects.DIG_SLOWDOWN, 200 * severity, 1);

        // Las calidades altas amortiguan un poco el abuso.
        if (tier.amplifier() < 2) {
            add(player, MobEffects.DARKNESS, 100 * severity, 0);
        }

        player.displayClientMessage(
                Component.translatable("highcraft.message.abuse").withStyle(ChatFormatting.RED), true);
    }

    private static void announceTolerance(Player player, HighCraftConfig config) {
        if (!config.showToleranceMessage) {
            return;
        }
        int tolerance = ToleranceManager.get(player);
        ChatFormatting color = tolerance >= config.heavyToleranceThreshold ? ChatFormatting.RED
                : tolerance >= config.heavyToleranceThreshold / 2 ? ChatFormatting.YELLOW
                : ChatFormatting.GREEN;
        player.displayClientMessage(
                Component.translatable("highcraft.message.tolerance", tolerance, config.maxTolerance)
                        .withStyle(color), true);
    }

    /**
     * Bajon al terminarse el colocon. Si para entonces el jugador ha vuelto a
     * consumir, no se aplica: sigue colocado.
     */
    private static void scheduleComedown(MinecraftServer server, Player player, CannabisTier tier,
                                         int duration, HighCraftConfig config) {
        if (server == null || !config.comedownEnabled || config.comedownDuration <= 0) {
            return;
        }
        ServerScheduler.schedule(server, duration + 1, () -> {
            if (player.isRemoved() || !player.isAlive() || player.hasEffect(ModEffects.HIGH.holder())) {
                return;
            }
            // Cuanto mejor la calidad, mas suave el bajon.
            int length = Math.max(20, config.comedownDuration - tier.amplifier() * 80);
            add(player, MobEffects.HUNGER, length, 0);
            add(player, MobEffects.MOVEMENT_SLOWDOWN, length, 0);
            add(player, MobEffects.WEAKNESS, length, 0);
            player.level().playSound(null, player.blockPosition(), ModSounds.COMEDOWN.get(),
                    SoundSource.PLAYERS, 0.5F, 1.0F);
            player.displayClientMessage(
                    Component.translatable("highcraft.message.comedown").withStyle(ChatFormatting.GRAY), true);
        });
    }

    private static void add(Player player, Holder<MobEffect> effect, int duration, int amplifier) {
        if (duration <= 0) {
            return;
        }
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false, true));
    }
}
