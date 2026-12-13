package com.elthisboy.highcraft.content.item;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.genetics.Genetics;
import com.elthisboy.highcraft.content.genetics.PlantSex;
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

    /** Rasgos de la semilla. Sin componente, los de por defecto. */
    public static Genetics geneticsOf(ItemStack stack) {
        Genetics genetics = stack.get(ModComponents.genetics());
        return genetics == null ? Genetics.DEFAULT : genetics;
    }

    /** Un stack de semillas de la calidad indicada. */
    public static ItemStack withTier(CannabisTier tier, int count) {
        return of(tier, Genetics.DEFAULT, count);
    }

    /**
     * Semillas de una calidad y unos rasgos. Lo normal (calidad normal, rasgos por
     * defecto) no lleva componentes, para que se apile con la semilla de la receta.
     */
    public static ItemStack of(CannabisTier tier, Genetics genetics, int count) {
        ItemStack stack = new ItemStack(
                com.elthisboy.highcraft.registry.ModItems.CANNABIS_SEED.get(), count);
        if (tier != CannabisTier.NORMAL) {
            stack.set(ModComponents.seedTier(), tier.ordinal());
        }
        if (!genetics.equals(Genetics.DEFAULT)) {
            stack.set(ModComponents.genetics(), genetics);
        }
        return stack;
    }

    /**
     * La planta nace con la calidad y los rasgos de la semilla. El sexo sale al azar
     * (mitad y mitad) y no se ve hasta que florece.
     */
    @Override
    @Nullable
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        if (state == null || !state.hasProperty(CannabisCropBlock.QUALITY)) {
            return state;
        }
        ItemStack seed = context.getItemInHand();
        PlantSex sex = context.getLevel().getRandom().nextBoolean() ? PlantSex.FEMALE : PlantSex.MALE;
        // Una semilla sin genetica propia (crafteo, cofres) saca una cepa al azar.
        com.elthisboy.highcraft.content.genetics.Genetics genetics = geneticsOf(seed);
        if (!seed.has(ModComponents.genetics())) {
            genetics = genetics.withStrain(com.elthisboy.highcraft.content.genetics.Strain.random(
                    context.getLevel().getRandom()));
        }
        return CannabisCropBlock.withGenetics(
                state.setValue(CannabisCropBlock.QUALITY, tierOf(seed).ordinal()).setValue(CannabisCropBlock.SEX, sex),
                genetics);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CannabisTooltips.quality(tooltip, tierOf(stack));
        CannabisTooltips.genetics(tooltip, geneticsOf(stack), stack.has(ModComponents.genetics()));
        CannabisTooltips.hint(tooltip, "highcraft.tooltip.seed");
    }
}
