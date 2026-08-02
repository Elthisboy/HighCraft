package com.elthisboy.highcraft.util;

import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Cola de tareas retrasadas que se ejecutan en el hilo del servidor.
 *
 * <p>Sustituye al {@code new Thread(...).sleep(5000)} que usaba el comestible:
 * aquel enfoque creaba un hilo por brownie, no se pausaba con el juego y podia
 * disparar el efecto despues de cerrar el mundo.
 *
 * <p>Cada loader tiene que llamar a {@link #tick} una vez por tick de servidor y
 * a {@link #clear} al parar el servidor.
 */
public final class ServerScheduler {

    private static final List<Task> TASKS = new ArrayList<>();

    private ServerScheduler() {
    }

    /** Ejecuta {@code action} dentro de {@code delayTicks} ticks de servidor. */
    public static void schedule(MinecraftServer server, int delayTicks, Runnable action) {
        synchronized (TASKS) {
            TASKS.add(new Task(server.getTickCount() + Math.max(0, delayTicks), action));
        }
    }

    public static void tick(MinecraftServer server) {
        List<Runnable> due = null;
        synchronized (TASKS) {
            if (TASKS.isEmpty()) {
                return;
            }
            long now = server.getTickCount();
            Iterator<Task> it = TASKS.iterator();
            while (it.hasNext()) {
                Task task = it.next();
                if (task.executeAt <= now) {
                    if (due == null) {
                        due = new ArrayList<>();
                    }
                    due.add(task.action);
                    it.remove();
                }
            }
        }
        if (due != null) {
            due.forEach(Runnable::run);
        }
    }

    public static void clear() {
        synchronized (TASKS) {
            TASKS.clear();
        }
    }

    private record Task(long executeAt, Runnable action) {
    }
}
