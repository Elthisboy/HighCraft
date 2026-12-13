package com.elthisboy.highcraft.data;

import com.elthisboy.highcraft.config.HighCraftConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tolerancia al cannabis de cada jugador, guardada en el mundo.
 *
 * <p>La version anterior intentaba leer y escribir NBT del jugador con
 * {@code writeCustomDataToNbt} sobre un {@code NbtCompound} recien creado, asi que
 * ni leia nada ni guardaba nada: la tolerancia era siempre 0. Aqui se usa
 * {@link SavedData}, que persiste en el archivo de guardado del mundo y funciona
 * igual en Fabric y en NeoForge sin mixins.
 */
public final class ToleranceData extends SavedData {

    public static final String FILE_ID = "highcraft_tolerance";

    private static final String KEY_PLAYERS = "players";
    private static final String KEY_UUID = "uuid";
    private static final String KEY_TOLERANCE = "tolerance";
    private static final String KEY_LAST_USE = "last_use";

    private final Map<UUID, Entry> entries = new HashMap<>();

    public ToleranceData() {
    }

    public static ToleranceData get(ServerLevel level) {
        // Siempre en el overworld: la tolerancia es del jugador, no de la dimension.
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ToleranceData::new, ToleranceData::load, null), FILE_ID);
    }

    public static ToleranceData load(CompoundTag tag, HolderLookup.Provider registries) {
        ToleranceData data = new ToleranceData();
        ListTag list = tag.getList(KEY_PLAYERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            if (!entryTag.hasUUID(KEY_UUID)) {
                continue;
            }
            data.entries.put(entryTag.getUUID(KEY_UUID),
                    new Entry(entryTag.getInt(KEY_TOLERANCE), entryTag.getLong(KEY_LAST_USE)));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.entries.forEach((uuid, entry) -> {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putUUID(KEY_UUID, uuid);
            entryTag.putInt(KEY_TOLERANCE, entry.tolerance);
            entryTag.putLong(KEY_LAST_USE, entry.lastUse);
            list.add(entryTag);
        });
        tag.put(KEY_PLAYERS, list);
        return tag;
    }

    /** Tolerancia actual, ya descontado el tiempo sin consumir. */
    public int getTolerance(UUID player, long gameTime) {
        Entry entry = this.entries.get(player);
        if (entry == null) {
            return 0;
        }
        int decayed = decay(entry, gameTime);
        if (decayed != entry.tolerance) {
            entry.lastUse = decayed == 0 ? gameTime : decayedLastUse(entry, gameTime);
            entry.tolerance = decayed;
            this.setDirty();
        }
        return entry.tolerance;
    }

    public void increment(UUID player, long gameTime) {
        increment(player, gameTime, 1);
    }

    /** Suma {@code amount} puntos (el bong suma mas que un porro). */
    public void increment(UUID player, long gameTime, int amount) {
        Entry entry = this.entries.computeIfAbsent(player, unused -> new Entry(0, gameTime));
        entry.tolerance = Math.min(decay(entry, gameTime) + Math.max(1, amount), HighCraftConfig.get().maxTolerance);
        entry.lastUse = gameTime;
        this.setDirty();
    }

    /** Para el comando de administracion y los tests. */
    public void setTolerance(UUID player, int value, long gameTime) {
        int clamped = Math.clamp(value, 0, HighCraftConfig.get().maxTolerance);
        this.entries.put(player, new Entry(clamped, gameTime));
        this.setDirty();
    }

    private static int decay(Entry entry, long gameTime) {
        long elapsed = gameTime - entry.lastUse;
        long perStep = HighCraftConfig.get().toleranceDecayTicks;
        if (elapsed < perStep) {
            return entry.tolerance;
        }
        long steps = elapsed / perStep;
        return (int) Math.max(0L, entry.tolerance - steps);
    }

    /**
     * Momento desde el que se cuenta el siguiente punto: se guarda el resto, para
     * que mirar la tolerancia a mitad de periodo no reinicie la cuenta.
     */
    private static long decayedLastUse(Entry entry, long gameTime) {
        long perStep = HighCraftConfig.get().toleranceDecayTicks;
        long steps = (gameTime - entry.lastUse) / perStep;
        return entry.lastUse + steps * perStep;
    }

    private static final class Entry {
        private int tolerance;
        private long lastUse;

        private Entry(int tolerance, long lastUse) {
            this.tolerance = tolerance;
            this.lastUse = lastUse;
        }
    }
}
