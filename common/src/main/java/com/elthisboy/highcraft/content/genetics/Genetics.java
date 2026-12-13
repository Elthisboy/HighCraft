package com.elthisboy.highcraft.content.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;

/**
 * Los tres rasgos heredables de una planta. Cada uno va de 0 (bajo) a 2 (alto).
 *
 * <ul>
 *   <li><b>vigor</b>: lo rapido que crece.</li>
 *   <li><b>rendimiento</b>: cuantas hojas suelta al cosecharla.</li>
 *   <li><b>potencia</b>: lo rapido que sube de calidad al cruzarla y la
 *       probabilidad de soltar hojas de la calidad siguiente.</li>
 * </ul>
 *
 * <p>Ademas lleva la cepa ({@link Strain}), que se hereda aparte.
 *
 * <p>La semilla los lleva como componente de item y la planta como propiedades de
 * bloque, asi que se ven en Jade y sobreviven a pistones y estructuras.
 */
public record Genetics(int vigor, int yield, int potency, Strain strain) {

    public static final int MIN = 0;
    public static final int MAX = 2;

    /** Lo que tiene cualquier semilla sin componente (crafteo, mundos viejos). */
    public static final Genetics DEFAULT = new Genetics(1, 1, 1);

    /** Probabilidad de que un rasgo cambie un punto al cruzar. */
    public static final float MUTATION_CHANCE = 0.12F;

    public static final Codec<Genetics> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(MIN, MAX).fieldOf("vigor").forGetter(Genetics::vigor),
            Codec.intRange(MIN, MAX).fieldOf("yield").forGetter(Genetics::yield),
            Codec.intRange(MIN, MAX).fieldOf("potency").forGetter(Genetics::potency),
            // Opcional: las semillas de antes de las cepas se leen como hibridas.
            Strain.CODEC.optionalFieldOf("strain", Strain.HYBRID).forGetter(Genetics::strain)
    ).apply(i, Genetics::new));

    public static final StreamCodec<ByteBuf, Genetics> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Genetics::vigor,
            ByteBufCodecs.VAR_INT, Genetics::yield,
            ByteBufCodecs.VAR_INT, Genetics::potency,
            ByteBufCodecs.VAR_INT.map(i -> Strain.values()[i], Strain::ordinal), Genetics::strain,
            Genetics::new);

    /** Hibrida: lo que eran todas las plantas antes de las cepas. */
    public Genetics(int vigor, int yield, int potency) {
        this(vigor, yield, potency, Strain.HYBRID);
    }

    public Genetics {
        strain = strain == null ? Strain.HYBRID : strain;
        vigor = clamp(vigor);
        yield = clamp(yield);
        potency = clamp(potency);
    }

    /**
     * Hija de dos plantas: cada rasgo sale de la madre o del padre al azar, y a veces
     * muta un punto arriba o abajo. Sin padre (autopolinizada) la madre hace de los dos.
     */
    public static Genetics cross(Genetics mother, Genetics father, RandomSource random) {
        return new Genetics(
                inherit(mother.vigor, father.vigor, random),
                inherit(mother.yield, father.yield, random),
                inherit(mother.potency, father.potency, random),
                Strain.cross(mother.strain, father.strain, random));
    }

    private static int inherit(int mother, int father, RandomSource random) {
        int value = random.nextBoolean() ? mother : father;
        if (random.nextFloat() < MUTATION_CHANCE) {
            value += random.nextBoolean() ? 1 : -1;
        }
        return clamp(value);
    }

    /** Multiplicador de la velocidad de crecimiento (vigor y cepa). */
    public float growthMultiplier() {
        float byVigor = switch (vigor) {
            case 0 -> 0.75F;
            case 2 -> 1.4F;
            default -> 1.0F;
        };
        return byVigor * strain.growth();
    }

    public Genetics withStrain(Strain value) {
        return new Genetics(vigor, yield, potency, value);
    }

    /** Multiplicador del tiempo que tarda en subir de calidad (menos es mejor). */
    public float crossbreedDelayMultiplier() {
        return switch (potency) {
            case 0 -> 1.3F;
            case 2 -> 0.7F;
            default -> 1.0F;
        };
    }

    /** Probabilidad de soltar ademas hojas de la calidad siguiente. */
    public static float mutationLeafChance(int potency) {
        return 0.04F + 0.06F * clamp(potency);
    }

    /** Suma de los tres rasgos, de 0 a 6: lo buena que es la linea en conjunto. */
    public int score() {
        return vigor + yield + potency;
    }

    public Genetics withYield(int value) {
        return new Genetics(vigor, value, potency, strain);
    }

    public static int clamp(int value) {
        return Math.max(MIN, Math.min(MAX, value));
    }
}
