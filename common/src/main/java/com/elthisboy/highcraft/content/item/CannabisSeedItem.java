package com.elthisboy.highcraft.content.item;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.registry.ModComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;


/**
 * Semilla de cannabis, que <b>hereda la calidad</b> de la planta de la que salio.
 *
 * <p>Antes la genetica no servia de nada a largo plazo: cruzabas plantas hasta
 * legendary, cosechabas, replantabas y volvias a calidad normal. Ahora la semilla
 * lleva la calidad encima (un componente de item) y la planta nace con ella, asi
 * que una linea genetica buena se conserva entre cosechas y entre partidas.
 */
public class CannabisSeedItem extends BlockItem {

    public CannabisSeedItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** Calidad de la semilla. Sin componente se asume la normal. */
    public static CannabisTier tierOf(ItemStack stack) {
        Integer ordinal = stack.get(ModComponents.seedTier());
        return ordinal == null ? CannabisTier.NORMAL : CannabisTier.byIndex(ordinal);
    }

    /** Un stack de semillas de la calidad indicada. */
    public static ItemStack withTier(CannabisTier tier, int count) {
        ItemStack stack = new ItemStack(
                com.elthisboy.highcraft.registry.ModItems.CANNABIS_SEED.get(), count);
        if (tier != CannabisTier.NORMAL) {
            stack.set(ModComponents.seedTier(), tier.ordinal());
        }
        return stack;
    }

    /** La planta nace con la calidad de la semilla que has puesto. */
    @Override
    @Nullable
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        if (state == null || !state.hasProperty(CannabisCropBlock.QUALITY)) {
            return state;
        }
        return state.setValue(CannabisCropBlock.QUALITY, tierOf(context.getItemInHand()).ordinal());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CannabisTooltips.quality(tooltip, tierOf(stack));
        CannabisTooltips.hint(tooltip, "highcraft.tooltip.seed");
    }
}
