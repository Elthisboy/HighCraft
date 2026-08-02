package com.elthisboy.highcraft.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;

/**
 * Componentes de datos propios (1.20.5+), lo que antes era NBT del item.
 *
 * <p>Ahora mismo solo uno: la calidad que lleva cargada la pipa. Es un registro
 * vanilla, asi que se declara igual que todo lo demas y vale para los dos loaders.
 */
public final class ModComponents {

    /** Calidad cargada en la pipa, guardada como el ordinal de CannabisTier. */
    public static final RegistryEntry<DataComponentType<?>> LOADED_TIER =
            ModRegistries.register(Registries.DATA_COMPONENT_TYPE, "loaded_tier",
                    () -> DataComponentType.<Integer>builder()
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.VAR_INT)
                            .build());

    /**
     * Calidad que lleva una semilla, para que la genetica se herede.
     *
     * <p>Sin esto cruzabas plantas hasta legendary, cosechabas, replantabas y
     * volvias a empezar de cero: todo el trabajo de cruce se perdia.
     */
    public static final RegistryEntry<DataComponentType<?>> SEED_TIER =
            ModRegistries.register(Registries.DATA_COMPONENT_TYPE, "seed_tier",
                    () -> DataComponentType.<Integer>builder()
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.VAR_INT)
                            .build());

    private ModComponents() {
    }

    @SuppressWarnings("unchecked")
    public static DataComponentType<Integer> loadedTier() {
        return (DataComponentType<Integer>) LOADED_TIER.get();
    }

    @SuppressWarnings("unchecked")
    public static DataComponentType<Integer> seedTier() {
        return (DataComponentType<Integer>) SEED_TIER.get();
    }

    public static void init() {
    }
}
