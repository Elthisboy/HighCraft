package com.elthisboy.highcraft.client;

import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Tinte verde en los bordes de la pantalla mientras estas colocado.
 *
 * <p>Es un degradado arriba y abajo, no un mixin al render: asi funciona igual en
 * los dos loaders y no se pelea con shaders ni con otros mods. Cada loader solo
 * tiene que llamar a {@link #render} en su evento de HUD.
 */
public final class HighOverlay {

    /** Verde hierba apagado: el suelo, lo que se ve fumando calidad normal. */
    private static final int TINT_BASE = 0x4CAF50;

    /** Verde puro y saturado, al que se tiende segun sube la calidad. */
    private static final int TINT_PURE = 0x1FE023;

    /** Opacidad del degradado con calidad normal (0-255). Sube con la calidad. */
    private static final int MAX_ALPHA = 140;

    /** Cuanto gana de opacidad cada nivel de calidad por encima de la normal. */
    private static final float ALPHA_PER_TIER = 0.25F;

    /** Nivel maximo que se tiene en cuenta para el color y la opacidad. */
    private static final int MAX_TIER = 3;

    /** Ticks de colocon que quedan cuando empieza a desvanecerse. */
    private static final int FADE_OUT_TICKS = 60;

    /** Proporcion de la altura de pantalla que ocupa cada franja. */
    private static final float BAND = 0.42F;

    private HighOverlay() {
    }

    public static void render(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight) {
        if (!HighCraftConfig.get().screenOverlay) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || Mc.hudHidden(minecraft)) {
            return;
        }

        MobEffectInstance high = player.getEffect(ModEffects.HIGH.holder());
        if (high == null) {
            return;
        }

        int alpha = alphaFor(high, player.tickCount);
        if (alpha <= 0) {
            return;
        }

        int color = (alpha << 24) | tintFor(high.getAmplifier());
        int band = (int) (screenHeight * BAND);
        graphics.fillGradient(0, 0, screenWidth, band, color, 0);
        graphics.fillGradient(0, screenHeight - band, screenWidth, screenHeight, 0, color);
    }

    /**
     * La intensidad sube con el nivel del efecto, late despacio y se desvanece
     * cuando el colocon esta a punto de acabarse.
     */
    /**
     * Cuanto mas pura la calidad, mas verde el tinte: se interpola del verde
     * apagado de la calidad normal al verde puro de la legendaria.
     */
    private static int tintFor(int amplifier) {
        float t = Math.clamp(amplifier / (float) MAX_TIER, 0.0F, 1.0F);
        int r = lerp((TINT_BASE >> 16) & 0xFF, (TINT_PURE >> 16) & 0xFF, t);
        int g = lerp((TINT_BASE >> 8) & 0xFF, (TINT_PURE >> 8) & 0xFF, t);
        int b = lerp(TINT_BASE & 0xFF, TINT_PURE & 0xFF, t);
        return (r << 16) | (g << 8) | b;
    }

    private static int lerp(int from, int to, float t) {
        return Math.round(from + (to - from) * t);
    }

    private static int alphaFor(MobEffectInstance high, int tickCount) {
        // La calidad normal ya da el verde "de base"; de ahi para arriba suma.
        float byLevel = 1.0F + ALPHA_PER_TIER * Math.min(high.getAmplifier(), MAX_TIER);
        float pulse = 0.85F + 0.15F * (float) Math.sin(tickCount / 25.0F);

        float fade = high.getDuration() >= FADE_OUT_TICKS
                ? 1.0F
                : high.getDuration() / (float) FADE_OUT_TICKS;

        float strength = (float) HighCraftConfig.get().screenOverlayStrength;

        return Math.min(255, (int) (MAX_ALPHA * byLevel * pulse * fade * strength));
    }
}
