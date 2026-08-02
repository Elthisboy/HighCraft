package com.elthisboy.highcraft.content;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Calidad del cannabis. Antes esto eran tres clases de item casi identicas y un
 * monton de {@code if (stack.isOf(X) || stack.isOf(Y) || ...)} repartidos por el
 * codigo; ahora toda la diferencia entre calidades vive aqui.
 *
 * <p>Para anadir una calidad nueva basta con anadir una constante: los items se
 * registran solos en {@code ModItems} y el datagen genera sus modelos, recetas y
 * loot. Lo unico que hay que hacer a mano son las texturas.
 */
public enum CannabisTier {

    /** Calidad base: efecto corto y resacon notable. */
    NORMAL("", "weed_joint", 0, 1200, 800, 1400, 70, 0.35F, ChatFormatting.GREEN),

    /** Calidad media: mas efecto positivo, menos efecto negativo. */
    PREMIUM("premium_", "premium_joint", 1, 1500, 1000, 1700, 90, 0.50F, ChatFormatting.AQUA),

    /** Calidad alta: efecto largo y casi sin penalizaciones. */
    PRIMO("primo_", "primo_joint", 2, 1800, 1200, 2000, 110, 0.70F, ChatFormatting.LIGHT_PURPLE),

    /** Calidad maxima: solo se consigue cruzando plantas primo. */
    LEGENDARY("legendary_", "legendary_joint", 3, 2400, 1600, 2600, 130, 0.90F, ChatFormatting.GOLD);

    private final String prefix;
    private final String jointId;
    private final int amplifier;
    private final int smokeDuration;
    private final int bongDuration;
    private final int edibleDuration;
    private final int jointUseTicks;
    private final float smeltExperience;
    private final ChatFormatting color;

    CannabisTier(String prefix, String jointId, int amplifier, int smokeDuration, int bongDuration,
                 int edibleDuration, int jointUseTicks, float smeltExperience, ChatFormatting color) {
        this.prefix = prefix;
        this.jointId = jointId;
        this.amplifier = amplifier;
        this.smokeDuration = smokeDuration;
        this.bongDuration = bongDuration;
        this.edibleDuration = edibleDuration;
        this.jointUseTicks = jointUseTicks;
        this.smeltExperience = smeltExperience;
        this.color = color;
    }

    /** Prefijo que llevan los ids de los items de esta calidad ({@code premium_joint}...). */
    public String prefix() {
        return this.prefix;
    }

    /** Nivel del efecto {@code highcraft:high} (0 = nivel I). */
    public int amplifier() {
        return this.amplifier;
    }

    /** Duracion base del colocon al fumar, en ticks. */
    public int smokeDuration() {
        return this.smokeDuration;
    }

    /** Duracion base del colocon al usar el bong (mas corta: el efecto es en area). */
    public int bongDuration() {
        return this.bongDuration;
    }

    /** Duracion base del colocon al comer (mas larga, pero tarda en subir). */
    public int edibleDuration() {
        return this.edibleDuration;
    }

    /** Ticks que cuesta fumarse el porro de esta calidad. */
    public int jointUseTicks() {
        return this.jointUseTicks;
    }

    /** Experiencia que da secar las hojas en el horno. */
    public float smeltExperience() {
        return this.smeltExperience;
    }

    public ChatFormatting color() {
        return this.color;
    }

    /**
     * Id del porro. Es el unico item que no sigue el patron del prefijo: la
     * calidad normal se llama {@code weed_joint} por compatibilidad con los
     * mundos y recetas que ya existen.
     */
    public String jointId() {
        return this.jointId;
    }

    /** Prefija un nombre de item con la calidad: {@code PRIMO.id("dried_marijuana")} -> {@code primo_dried_marijuana}. */
    public String id(String suffix) {
        return this.prefix + suffix;
    }

    /** Nombre traducible de la calidad, ya coloreado. */
    public MutableComponent displayName() {
        return Component.translatable("highcraft.tier." + name().toLowerCase(java.util.Locale.ROOT))
                .withStyle(this.color);
    }

    /** La calidad inmediatamente superior, o {@code this} si ya es la maxima. */
    public CannabisTier next() {
        int index = ordinal() + 1;
        return index < values().length ? values()[index] : this;
    }

    public boolean isMax() {
        return ordinal() == values().length - 1;
    }

    public static CannabisTier byAmplifier(int amplifier) {
        for (CannabisTier tier : values()) {
            if (tier.amplifier == amplifier) {
                return tier;
            }
        }
        return NORMAL;
    }

    /** Calidad a partir del valor de la propiedad de bloque {@code quality}. */
    public static CannabisTier byIndex(int index) {
        CannabisTier[] tiers = values();
        return tiers[Math.clamp(index, 0, tiers.length - 1)];
    }
}
