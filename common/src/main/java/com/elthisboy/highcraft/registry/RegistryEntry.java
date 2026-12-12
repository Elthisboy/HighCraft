package com.elthisboy.highcraft.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * Referencia a un objeto declarado en {@link ModRegistries}.
 *
 * <p>El objeto <b>no</b> se crea al declararlo, sino cuando el loader lo registra.
 * Es obligatorio: los constructores de {@code Block} y {@code Item} reservan hueco
 * en el registro vanilla, y en NeoForge los registros estan congelados fuera de
 * {@code RegisterEvent} ("Registry is already frozen"). Fabric es mas permisivo,
 * pero asi los dos loaders hacen exactamente lo mismo.
 */
public final class RegistryEntry<T> implements Supplier<T> {

    private final ResourceKey<T> key;
    private final Supplier<? extends T> factory;
    private T value;
    private Holder<T> holder;

    RegistryEntry(ResourceKey<T> key, Supplier<? extends T> factory) {
        this.key = key;
        this.factory = factory;
    }

    public ResourceKey<T> key() {
        return this.key;
    }

    public Identifier id() {
        return this.key.identifier();
    }

    /**
     * Crea la instancia si aun no existe y la devuelve. Esto solo lo llama el
     * codigo de registro de cada loader.
     */
    public T createOrGet() {
        if (this.value == null) {
            this.value = this.factory.get();
        }
        return this.value;
    }

    /** La instancia ya registrada. */
    @Override
    public T get() {
        if (this.value == null) {
            throw new IllegalStateException(this.key.identifier() + " todavia no esta registrado. "
                    + "No llames a get() al inicializar clases: hazlo en tiempo de juego.");
        }
        return this.value;
    }

    /** Holder del objeto ya registrado. */
    @SuppressWarnings("unchecked")
    public Holder<T> holder() {
        if (this.holder == null) {
            Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(this.key.registry());
            if (registry == null) {
                throw new IllegalStateException("Registro desconocido: " + this.key.registry());
            }
            this.holder = registry.wrapAsHolder(get());
        }
        return this.holder;
    }

    @Override
    public String toString() {
        return "RegistryEntry[" + this.key.identifier() + "]";
    }
}
