package com.elthisboy.highcraft.content.item;

import com.elthisboy.highcraft.content.genetics.Genetics;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;


/** Lineas de tooltip compartidas por todo lo que lleva cannabis. */
public final class CannabisTooltips {

    private CannabisTooltips() {
    }

    /** "Calidad: Primo" */
    public static void quality(Consumer<Component> tooltip, CannabisTier tier) {
        tooltip.accept(Component.translatable("highcraft.tooltip.quality", tier.displayName())
                .withStyle(ChatFormatting.GRAY));
    }

    /** "Colocon: ~60 s" */
    public static void duration(Consumer<Component> tooltip, int ticks) {
        tooltip.accept(Component.translatable("highcraft.tooltip.duration", seconds(ticks))
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    /** "Vigor: Alto  Rendimiento: Medio  Potencia: Bajo", una linea por rasgo. */
    public static void genetics(Consumer<Component> tooltip, Genetics genetics) {
        genetics(tooltip, genetics, true);
    }

    /** Con {@code strainKnown} falso (semilla sin genetica) la cepa sale "al azar". */
    public static void genetics(Consumer<Component> tooltip, Genetics genetics, boolean strainKnown) {
        Component strain = strainKnown
                ? Component.translatable(genetics.strain().translationKey()).withStyle(genetics.strain().color())
                : Component.translatable("highcraft.strain.random").withStyle(ChatFormatting.DARK_GRAY);
        tooltip.accept(Component.translatable("highcraft.strain", strain).withStyle(ChatFormatting.GRAY));
        trait(tooltip, "vigor", genetics.vigor());
        trait(tooltip, "yield", genetics.yield());
        trait(tooltip, "potency", genetics.potency());
    }

    private static void trait(Consumer<Component> tooltip, String trait, int level) {
        ChatFormatting color = level >= Genetics.MAX ? ChatFormatting.GREEN
                : level <= Genetics.MIN ? ChatFormatting.RED : ChatFormatting.GRAY;
        tooltip.accept(Component.translatable("highcraft.trait." + trait,
                Component.translatable("highcraft.trait.level." + level).withStyle(color))
                .withStyle(ChatFormatting.GRAY));
    }

    /** Linea de ayuda suelta. */
    public static void hint(Consumer<Component> tooltip, String key) {
        tooltip.accept(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static String seconds(int ticks) {
        return String.valueOf(Math.round(ticks / 20.0F));
    }
}
