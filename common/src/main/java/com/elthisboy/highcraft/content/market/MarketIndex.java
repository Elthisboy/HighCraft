package com.elthisboy.highcraft.content.market;

import net.minecraft.util.RandomSource;

/**
 * Las cuentas del mercado, sin nada de Minecraft que no sea el azar: asi se
 * prueban solas.
 *
 * <p>Cada calidad tiene una "presion" de 0 a {@link #MAX}: lo que encarecen hoy
 * sus tratos con el comerciante respecto al precio base (0,4 = un 40 % mas). Cada
 * dia se mueve un poco al azar y tira hacia {@link #MEAN}, asi que hay rachas de
 * precios buenos y malos pero nunca se dispara.
 */
public final class MarketIndex {

    public static final double MIN = 0.0D;
    public static final double MAX = 0.6D;
    public static final double MEAN = 0.15D;
    /** Cuanto vuelve hacia la media cada dia. */
    public static final double PULL = 0.3D;
    /** Cuanto puede moverse al azar en un dia, arriba o abajo. */
    public static final double SWING = 0.12D;

    private MarketIndex() {
    }

    /** La presion de manhana. */
    public static double step(double pressure, RandomSource random) {
        double next = pressure + (MEAN - pressure) * PULL + (random.nextDouble() * 2.0D - 1.0D) * SWING;
        return Math.clamp(next, MIN, MAX);
    }

    /**
     * Demanda vanilla que da esa presion. Vanilla encarece el trato en
     * {@code base * demanda * multiplicador}, asi que la demanda es presion /
     * multiplicador.
     */
    public static int demandFor(double pressure, float priceMultiplier) {
        if (priceMultiplier <= 0.0F) {
            return 0;
        }
        return (int) Math.round(Math.clamp(pressure, MIN, MAX) / priceMultiplier);
    }

    /** "+25 %" para mostrar. */
    public static int percent(double pressure) {
        return (int) Math.round(pressure * 100.0D);
    }
}
