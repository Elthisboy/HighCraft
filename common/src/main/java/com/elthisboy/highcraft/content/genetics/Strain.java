package com.elthisboy.highcraft.content.genetics;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

/**
 * Cepa de una planta. Cambia como se cultiva, no el colocon:
 *
 * <ul>
 *   <li><b>Indica</b>: planta baja y compacta, crece un 25% mas rapido.</li>
 *   <li><b>Sativa</b>: alta y lenta (un 20% mas), pero suelta una hoja mas al cosecharla madura.</li>
 *   <li><b>Hibrida</b>: el termino medio.</li>
 * </ul>
 *
 * <p>Las semillas sin genetica (crafteo, cofres, mundos viejos) sacan una cepa al
 * azar al plantarlas; despues se hereda al cruzar.
 */
public enum Strain implements StringRepresentable {
    INDICA(1.25F, 0, ChatFormatting.DARK_PURPLE),
    SATIVA(0.8F, 1, ChatFormatting.GOLD),
    HYBRID(1.0F, 0, ChatFormatting.DARK_GREEN);

    public static final Codec<Strain> CODEC = StringRepresentable.fromEnum(Strain::values);

    private final float growth;
    private final int extraLeaves;
    private final ChatFormatting color;

    Strain(float growth, int extraLeaves, ChatFormatting color) {
        this.growth = growth;
        this.extraLeaves = extraLeaves;
        this.color = color;
    }

    public float growth() {
        return this.growth;
    }

    public int extraLeaves() {
        return this.extraLeaves;
    }

    public ChatFormatting color() {
        return this.color;
    }

    public String translationKey() {
        return "highcraft.strain." + getSerializedName();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /**
     * Cepa de la hija. Iguales: la misma. Indica con Sativa: Hibrida. Con una
     * Hibrida por medio sale la de cualquiera de los dos padres.
     */
    public static Strain cross(Strain mother, Strain father, RandomSource random) {
        if (mother == father) {
            return mother;
        }
        if (mother != HYBRID && father != HYBRID) {
            return HYBRID;
        }
        return random.nextBoolean() ? mother : father;
    }

    /** Cepa para una semilla que no tiene ninguna. */
    public static Strain random(RandomSource random) {
        return values()[random.nextInt(values().length)];
    }
}
