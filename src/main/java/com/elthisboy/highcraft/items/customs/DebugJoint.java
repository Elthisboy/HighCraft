package com.elthisboy.highcraft.items.customs;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DebugJoint extends Item {
    public DebugJoint(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        System.out.println(">> use() llamado");
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }



    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks) {
        System.out.println(">> onUseTick(): " + remainingUseTicks);
        if (level.isClientSide && entity instanceof Player player) {
            if (level.getRandom().nextFloat() < 0.35F) {
                Vec3 look = player.getLookAngle();
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        player.getX() + look.x * 0.5,
                        player.getEyeY() - 0.2,
                        player.getZ() + look.z * 0.5,
                        look.x * 0.05, 0.01, look.z * 0.05);
            }
        }
        if (!level.isClientSide && remainingUseTicks % 20 == 0) {
            level.playSound(null, entity.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.PLAYERS, 0.4F, 1.0F + level.getRandom().nextFloat() * 0.2F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        System.out.println(">> finishUsingItem()");
        if (!level.isClientSide && entity instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600, 1));
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 300, 1));

            level.playSound(null, player.blockPosition(),
                    SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.PLAYERS,
                    0.6F, 0.9F);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }
}
