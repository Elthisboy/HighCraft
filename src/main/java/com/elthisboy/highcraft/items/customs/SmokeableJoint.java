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
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SmokeableJoint extends Item {
    public SmokeableJoint(Properties properties) {
        super(properties.food(new FoodProperties.Builder()
                .nutrition(0)
                .alwaysEdible()
                .build()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    public int getUseDuration(ItemStack stack) {
        return 70; // 3.5 segundos
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN; // Usamos TOOT_HORN para la animación de fumar
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks) {
        if (level.isClientSide && entity instanceof Player player) {
            RandomSource random = level.getRandom();
            if (random.nextFloat() < 0.3F) {
                Vec3 look = player.getLookAngle();
                double x = player.getX() + look.x * 0.5;
                double y = player.getEyeY() - 0.2;
                double z = player.getZ() + look.z * 0.5;

                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x, y, z,
                        look.x * 0.05, 0.01, look.z * 0.05);
            }
        }

        if (!level.isClientSide && remainingUseTicks % 20 == 0) {
            level.playSound(null, entity.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.PLAYERS, 0.4F, 1.1F + level.getRandom().nextFloat() * 0.2F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Aplicamos todos los efectos que especificaste
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 1000, 10));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 300, 1));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 5));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 800, 15));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 400, 5));
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 20, 1));
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 10, 1));
            player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10, 2));

            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.PLAYERS, 0.35F, 1.0F);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }
}