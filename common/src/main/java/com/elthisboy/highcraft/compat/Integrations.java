package com.elthisboy.highcraft.compat;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Que integraciones opcionales se han activado en esta partida. Cada plugin se
 * apunta aqui cuando su mod lo carga; las pruebas en el juego comprueban que
 * ningun mod instalado se ha quedado sin su integracion.
 */
public final class Integrations {

    /** Id del mod -> nombre de nuestra integracion con el. */
    public static final Map<String, String> BY_MOD = Map.of(
            "jade", "jade",
            "jei", "jei",
            "roughlyenoughitems", "rei",
            "wthit", "wthit",
            "theoneprobe", "top",
            "computercraft", "cc",
            "modmenu", "modmenu");

    private static final Set<String> ACTIVE = ConcurrentHashMap.newKeySet();

    private Integrations() {
    }

    public static void mark(String integration) {
        ACTIVE.add(integration);
    }

    public static boolean isActive(String integration) {
        return ACTIVE.contains(integration);
    }

    /**
     * Crea una clase de integracion por su nombre. Asi el codigo de arranque no la
     * referencia directamente y compila tambien en las versiones donde ese mod no
     * existe (alli la clase no entra en el jar y el mod tampoco puede estar cargado).
     */
    public static Object create(String className) {
        try {
            return Class.forName(className).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Integration class missing: " + className, e);
        }
    }

    /** Llama a un metodo estatico sin argumentos de una clase de integracion. */
    public static void callStatic(String className, String method) {
        try {
            Class.forName(className).getMethod(method).invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Integration call failed: " + className + "." + method, e);
        }
    }
}
