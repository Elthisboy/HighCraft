package com.elthisboy.highcraft.content.item;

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

    /** Linea de ayuda suelta. */
    public static void hint(Consumer<Component> tooltip, String key) {
        tooltip.accept(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static String seconds(int ticks) {
        return String.valueOf(Math.round(ticks / 20.0F));
    }
}
