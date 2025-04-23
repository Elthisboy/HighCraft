package com.elthisboy.highcraft.items;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SmokableJoint extends Item {
    public SmokableJoint(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand); // Inicia el uso prolongado
        return TypedActionResult.consume(user.getStackInHand(hand));
    }


    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 70; // 7 segundos = 7 * 20 ticks
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.TOOT_HORN; // o EAT, según prefieras
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world.isClient && user instanceof PlayerEntity player) {
            if (world.random.nextFloat() < 0.3F) {
                Vec3d look = player.getRotationVec(1.0F); // dirección hacia donde mira
                double x = player.getX() + look.x * 0.5;
                double y = player.getEyeY() - 0.2; // un poco más abajo para simular la boca
                double z = player.getZ() + look.z * 0.5;

                world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x, y, z,
                        look.x * 0.05, 0.01, look.z * 0.05);
            }
        }

        if (!world.isClient && remainingUseTicks % 20 == 0) {
            world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_CAMPFIRE_CRACKLE,
                    SoundCategory.PLAYERS, 0.4F, 1.1F + world.random.nextFloat() * 0.2F);
        }
    }



    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient) {
            // Aplica un efecto, por ejemplo, regeneración por 5 segundos
            if (user instanceof PlayerEntity player) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 3)); // 5 segundos
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 300, 2)); // 5 segundos
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 400, 5)); // 5 segundos
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 400, 4)); // 5 segundos

                // Reproduce sonido
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE,
                        SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
        }

        // Si quieres que el ítem se consuma (como una comida)
        if (user instanceof PlayerEntity player && !player.getAbilities().creativeMode) {
            stack.decrement(1);
        }

        return stack;
    }

}

