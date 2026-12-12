package com.elthisboy.highcraft.content.item;

import com.elthisboy.highcraft.compat.Mc;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModComponents;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.world.InteractionResult;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;


/**
 * Pipa de madera reutilizable.
 *
 * <p>Funciona en dos pasos, como el bong:
 * <ol>
 *   <li>Con la pipa vacia, clic derecho: coge marihuana seca del inventario y la
 *       <b>carga</b>. Se ve en el propio item (la cazoleta se llena del color de
 *       la calidad) y en el tooltip.</li>
 *   <li>Con la pipa cargada, mantener clic derecho: te la fumas y se gasta la
 *       carga, no la pipa.</li>
 * </ol>
 *
 * <p>Antes tiraba del inventario en silencio al terminar de fumar, asi que no
 * habia forma de saber si estaba cargada ni con que calidad.
 */
public class PipeItem extends SmokeableItem {

    private static final int DURABILITY = 64;
    private static final int USE_TICKS = 50;

    public PipeItem(Properties properties) {
        super(properties.durability(DURABILITY), CannabisTier.NORMAL, USE_TICKS);
    }

    @Override
    protected boolean consumesItself() {
        return false;
    }

    // ── Carga ────────────────────────────────────────────────────────────────

    /** Calidad cargada, o {@code null} si esta vacia. */
    @Nullable
    public static CannabisTier loadedTier(ItemStack stack) {
        Integer ordinal = stack.get(ModComponents.loadedTier());
        return ordinal == null ? null : CannabisTier.byIndex(ordinal);
    }

    private static void setLoaded(ItemStack stack, @Nullable CannabisTier tier) {
        if (tier == null) {
            stack.remove(ModComponents.loadedTier());
        } else {
            stack.set(ModComponents.loadedTier(), tier.ordinal());
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (loadedTier(stack) != null) {
            // Ya cargada: a fumar.
            return super.use(level, player, hand);
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        CannabisTier tier = takeFromInventory(player);
        if (tier == null) {
            player.sendOverlayMessage(Component.translatable("item.highcraft.wood_pipe.requires")
                    .withStyle(ChatFormatting.GRAY));
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.PLAYERS, 0.3F, 1.4F);
            return InteractionResult.FAIL;
        }

        setLoaded(stack, tier);
        level.playSound(null, player.blockPosition(), Mc.grassPlace(),
                SoundSource.PLAYERS, 0.6F, 1.1F);
        player.sendOverlayMessage(Component.translatable("item.highcraft.wood_pipe.loaded",
                tier.displayName()));
        return InteractionResult.CONSUME;
    }

    /** Coge una unidad de marihuana seca del inventario, la mejor que lleves. */
    @Nullable
    private static CannabisTier takeFromInventory(Player player) {
        Inventory inventory = player.getInventory();
        CannabisTier[] tiers = CannabisTier.values();

        for (int index = tiers.length - 1; index >= 0; index--) {
            CannabisTier tier = tiers[index];
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                ItemStack candidate = inventory.getItem(slot);
                if (candidate.is(ModItems.dried(tier))) {
                    if (!player.getAbilities().instabuild) {
                        candidate.shrink(1);
                    }
                    return tier;
                }
            }
        }
        return null;
    }

    // ── Fumar ────────────────────────────────────────────────────────────────

    @Override
    @Nullable
    protected CannabisTier consumeMaterial(Player player, ItemStack stack) {
        CannabisTier tier = loadedTier(stack);
        if (tier != null) {
            setLoaded(stack, null);
        }
        return tier;
    }

    @Override
    protected void afterSmoke(Player player, ItemStack stack) {
        stack.hurtAndBreak(1, player, player.getUsedItemHand());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CannabisTier tier = loadedTier(stack);
        if (tier == null) {
            CannabisTooltips.hint(tooltip, "item.highcraft.wood_pipe.empty");
        } else {
            tooltip.accept(Component.translatable("item.highcraft.wood_pipe.loaded", tier.displayName())
                    .withStyle(ChatFormatting.GRAY));
            CannabisTooltips.duration(tooltip, tier.smokeDuration());
        }
        CannabisTooltips.hint(tooltip, "highcraft.tooltip.pipe");
    }
}
