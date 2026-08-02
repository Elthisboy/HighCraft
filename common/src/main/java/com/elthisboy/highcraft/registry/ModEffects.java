package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.content.effect.HighEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {

    public static final RegistryEntry<MobEffect> HIGH =
            ModRegistries.register(Registries.MOB_EFFECT, "high", HighEffect::new);

    private ModEffects() {
    }

    public static void init() {
    }
}
