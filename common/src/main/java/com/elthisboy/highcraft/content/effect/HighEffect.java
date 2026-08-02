package com.elthisboy.highcraft.content.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * El efecto {@code highcraft:high}.
 *
 * <p>Por si solo no hace nada mecanicamente: es el "contenedor" visible en el HUD
 * que marca cuanto dura el colocon. Los efectos concretos (vision nocturna,
 * nausea, etc.) los aplica {@link CannabisEffects} segun la calidad.
 */
public class HighEffect extends MobEffect {

    /** Verde hierba. */
    private static final int COLOR = 0x7CFC00;

    public HighEffect() {
        super(MobEffectCategory.NEUTRAL, COLOR);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false;
    }
}
