package com.elthisboy.highcraft.content.item;

import com.elthisboy.highcraft.content.CannabisTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Lineas de tooltip compartidas por todo lo que lleva cannabis. */
public final class CannabisTooltips {

    private CannabisTooltips() {
    }

    /** "Calidad: Primo" */
    public static void quality(List<Component> tooltip, CannabisTier tier) {
        tooltip.add(Component.translatable("highcraft.tooltip.quality", tier.displayName())
                .withStyle(ChatFormatting.GRAY));
    }

    /** "Colocon: ~60 s" */
    public static void duration(List<Component> tooltip, int ticks) {
        tooltip.add(Component.translatable("highcraft.tooltip.duration", seconds(ticks))
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    /** Linea de ayuda suelta. */
    public static void hint(List<Component> tooltip, String key) {
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static String seconds(int ticks) {
        return String.valueOf(Math.round(ticks / 20.0F));
    }
}
