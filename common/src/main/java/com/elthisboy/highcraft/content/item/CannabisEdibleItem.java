package com.elthisboy.highcraft.content.item;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.effect.CannabisEffects;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.util.ServerScheduler;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;


/**
 * Comestible de cannabis (brownie).
 *
 * <p>Se come como cualquier comida, pero el colocon tarda {@link #ONSET_DELAY}
 * ticks en subir: a cambio dura mas que fumado.
 *
 * <p>La version anterior implementaba ese retraso con {@code new Thread(...)} y
 * {@code Thread.sleep(5000)}: un hilo por brownie, que no se pausaba al pausar el
 * juego y podia ejecutarse despues de salir del mundo. Ahora se usa
 * {@link ServerScheduler}, que va al ritmo de los ticks del servidor.
 */
public class CannabisEdibleItem extends Item {

    private static final int EAT_TICKS = 32;
    private static final int NUTRITION = 4;
    private static final float SATURATION = 0.3F;

    private final CannabisTier tier;

    public CannabisEdibleItem(Properties properties, CannabisTier tier) {
        super(properties);
        this.tier = tier;
    }

    public CannabisTier tier() {
        return this.tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CannabisTooltips.quality(tooltip, this.tier);
        CannabisTooltips.duration(tooltip, this.tier.edibleDuration());
        tooltip.accept(Component.translatable("highcraft.tooltip.onset",
                        CannabisTooltips.seconds(HighCraftConfig.get().edibleOnsetTicks))
                .withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return EAT_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return stack;
        }

        player.getFoodData().eat(NUTRITION, SATURATION);

        int onset = HighCraftConfig.get().edibleOnsetTicks;

        // Mareo leve mientras "sube".
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, Math.max(20, onset), 0, false, false, false));

        MinecraftServer server = level.getServer();
        if (server != null) {
            CannabisTier scheduled = this.tier;
            ServerScheduler.schedule(server, onset, () -> {
                if (player.isAlive() && !player.isRemoved()) {
                    CannabisEffects.applyHigh(player, scheduled, scheduled.edibleDuration());
                }
            });
        }

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }
}
