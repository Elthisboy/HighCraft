package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Registro diferido y agnostico del loader.
 *
 * <p>El codigo comun declara aqui todo su contenido en orden. Despues, cada loader
 * lo vuelca a su manera:
 * <ul>
 *   <li><b>Fabric</b>: {@code Registry.register(...)} directo al arrancar el mod.</li>
 *   <li><b>NeoForge</b>: dentro de {@code RegisterEvent}, que es el unico momento
 *       en el que los registros vanilla estan abiertos.</li>
 * </ul>
 *
 * <p>El orden de insercion se conserva, asi que tambien sirve para ordenar la
 * pestana del creativo sin depender del orden alfabetico del registro.
 */
public final class ModRegistries {

    private static final Map<ResourceKey<? extends Registry<?>>, List<RegistryEntry<?>>> ENTRIES = new LinkedHashMap<>();

    private ModRegistries() {
    }

    /**
     * Declara una entrada. La instancia la crea {@code factory} en el momento del
     * registro, no ahora: ver {@link RegistryEntry}.
     */
    /** Como {@link #register}, para fabricas que reciben su clave (codigo compartido con 1.21.11). */
    public static <T> RegistryEntry<T> registerKeyed(ResourceKey<? extends Registry<T>> registry, String name,
                                                     java.util.function.Function<ResourceKey<T>, ? extends T> factory) {
        ResourceKey<T> key = ResourceKey.create(registry, HighCraft.id(name));
        return register(registry, name, () -> factory.apply(key));
    }

    public static <T> RegistryEntry<T> register(ResourceKey<? extends Registry<T>> registry, String name,
                                                Supplier<? extends T> factory) {
        ResourceKey<T> key = ResourceKey.create(registry, HighCraft.id(name));
        RegistryEntry<T> entry = new RegistryEntry<>(key, factory);
        ENTRIES.computeIfAbsent(registry, unused -> new ArrayList<>()).add(entry);
        return entry;
    }

    /** Todas las entradas declaradas para un registro concreto, en orden de declaracion. */
    public static List<RegistryEntry<?>> entriesFor(ResourceKey<? extends Registry<?>> registry) {
        return Collections.unmodifiableList(ENTRIES.getOrDefault(registry, List.of()));
    }

    /** Registros para los que hay algo que registrar. */
    public static Set<ResourceKey<? extends Registry<?>>> registries() {
        return Collections.unmodifiableSet(ENTRIES.keySet());
    }

    public static int size() {
        return ENTRIES.values().stream().mapToInt(List::size).sum();
    }
}
