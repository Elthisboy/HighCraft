package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

/**
 * Sonidos propios del mod.
 *
 * <p>Los archivos estan en {@code assets/highcraft/sounds} y se declaran en
 * {@code assets/highcraft/sounds.json}. Lo que todavia no tiene sonido propio
 * sigue usando uno de vanilla; la lista de los que faltan esta en ROADMAP.md.
 */
public final class ModSounds {

    /** Calada. Suena una vez al empezar a fumar, no en bucle. */
    public static final RegistryEntry<SoundEvent> SMOKE_INHALE = register("smoke_inhale");

    /** Soltar el humo al terminar. */
    public static final RegistryEntry<SoundEvent> SMOKE_EXHALE = register("smoke_exhale");

    /** Borboteo del bong. */
    public static final RegistryEntry<SoundEvent> BONG_BUBBLE = register("bong_bubble");

    /** Papel al liar en la mesa. */
    public static final RegistryEntry<SoundEvent> ROLLING = register("rolling");

    private ModSounds() {
    }

    private static RegistryEntry<SoundEvent> register(String name) {
        return ModRegistries.register(Registries.SOUND_EVENT, name,
                () -> SoundEvent.createVariableRangeEvent(HighCraft.id(name)));
    }

    public static void init() {
    }
}
