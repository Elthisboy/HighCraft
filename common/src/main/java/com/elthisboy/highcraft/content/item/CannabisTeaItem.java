package com.elthisboy.highcraft.content.item;

import net.minecraft.world.InteractionResultHolder;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.effect.CannabisEffects;
import com.elthisboy.highcraft.util.ServerScheduler;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Te de cannabis. Se bebe; el colocon sube en la mitad de tiempo que un brownie
 * y dura lo que fumado. Devuelve la botella.
 */
public class CannabisTeaItem extends Item {

    private static final int DRINK_TICKS = 32;

    private final CannabisTier tier;

    public CannabisTeaItem(Properties properties, CannabisTier tier) {
        super(properties);
        this.tier = tier;
    }

    public CannabisTier tier() {
        return this.tier;
    }

    public static int onsetTicks() {
        return HighCraftConfig.get().edibleOnsetTicks / 2;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, TooltipFlag flag) {
        Consumer<Component> tooltip = lines::add;
        CannabisTooltips.quality(tooltip, this.tier);
        CannabisTooltips.duration(tooltip, this.tier.smokeDuration());
        tooltip.accept(Component.translatable("highcraft.tooltip.onset", CannabisTooltips.seconds(onsetTicks()))
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return DRINK_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return stack;
        }
        MinecraftServer server = level.getServer();
        if (server != null) {
            CannabisTier scheduled = this.tier;
            ServerScheduler.schedule(server, onsetTicks(), () -> {
                if (player.isAlive() && !player.isRemoved()) {
                    CannabisEffects.applyHigh(player, scheduled, scheduled.smokeDuration());
                }
            });
        }
        if (player.getAbilities().instabuild) {
            return stack;
        }
        stack.shrink(1);
        if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        if (!player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) {
            player.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        }
        return stack;
    }
}
