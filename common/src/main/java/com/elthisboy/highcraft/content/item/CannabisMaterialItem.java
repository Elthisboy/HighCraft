package com.elthisboy.highcraft.content.item;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;


/**
 * Materia prima: hojas y marihuana seca.
 *
 * <p>No hace nada al usarla; existe solo para llevar la calidad encima y poder
 * enseñarla en el tooltip.
 */
public class CannabisMaterialItem extends Item {

    /** Que es el item, para elegir la linea de ayuda del tooltip. */
    public enum Kind {
        LEAVES("highcraft.tooltip.leaves"),
        DRIED("highcraft.tooltip.dried"),
        BUTTER("highcraft.tooltip.butter");

        private final String hintKey;

        Kind(String hintKey) {
            this.hintKey = hintKey;
        }
    }

    private final CannabisTier tier;
    private final Kind kind;

    public CannabisMaterialItem(Properties properties, CannabisTier tier, Kind kind) {
        super(properties);
        this.tier = tier;
        this.kind = kind;
    }

    public CannabisTier tier() {
        return this.tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CannabisTooltips.quality(tooltip, this.tier);
        CannabisTooltips.hint(tooltip, this.kind.hintKey);
    }
}
