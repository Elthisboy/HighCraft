package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

/**
 * Sonidos propios del mod.
 *
 * <p>Los archivos estan en {@code assets/highcraft/sounds} y se declaran en
 * {@code assets/highcraft/sounds.json}. Los cuatro primeros son grabaciones del
 * autor; el resto se sintetizan con el motor de sonido del estudio.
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

    // ── Sintetizados (projects/highcraft/sounds.py en el estudio) ────────────

    /** Polen saliendo de un macho al polinizar. */
    public static final RegistryEntry<SoundEvent> POLLINATE = register("pollinate");

    /** La lampara cambia de ciclo de luz. */
    public static final RegistryEntry<SoundEvent> LAMP_SWITCH = register("lamp_switch");

    /** Colgar hojas en el secadero. */
    public static final RegistryEntry<SoundEvent> RACK_HANG = register("rack_hang");

    /** Una tanda del secadero termina. */
    public static final RegistryEntry<SoundEvent> RACK_DONE = register("rack_done");

    /** Mechero al encender. */
    public static final RegistryEntry<SoundEvent> LIGHTER = register("lighter");

    /** Empieza el colocon. */
    public static final RegistryEntry<SoundEvent> HIGH_ONSET = register("high_onset");

    /** Se pasa el colocon. */
    public static final RegistryEntry<SoundEvent> COMEDOWN = register("comedown");

    private ModSounds() {
    }

    private static RegistryEntry<SoundEvent> register(String name) {
        return ModRegistries.register(Registries.SOUND_EVENT, name,
                () -> SoundEvent.createVariableRangeEvent(HighCraft.id(name)));
    }

    public static void init() {
    }
}
