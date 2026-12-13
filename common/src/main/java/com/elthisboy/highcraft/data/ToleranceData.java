package com.elthisboy.highcraft.data;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

    /** Una fila del archivo: mismo formato que escribia 1.21.1, asi que los mundos viejos cargan. */
    private record Stored(UUID uuid, int tolerance, long lastUse) {
    }

    private static final Codec<Stored> STORED_CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf(KEY_UUID).forGetter(Stored::uuid),
            Codec.INT.optionalFieldOf(KEY_TOLERANCE, 0).forGetter(Stored::tolerance),
            Codec.LONG.optionalFieldOf(KEY_LAST_USE, 0L).forGetter(Stored::lastUse)
    ).apply(i, Stored::new));

    public static final Codec<ToleranceData> CODEC = RecordCodecBuilder.create(i -> i.group(
            STORED_CODEC.listOf().optionalFieldOf(KEY_PLAYERS, List.of()).forGetter(ToleranceData::stored)
    ).apply(i, ToleranceData::fromStored));

    // Sin datafixer propio: el de command_storage no toca este formato.
    private static final SavedDataType<ToleranceData> TYPE = new SavedDataType<>(
            HighCraft.id(FILE_ID), ToleranceData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    public static ToleranceData get(ServerLevel level) {
        // Siempre en el overworld: la tolerancia es del jugador, no de la dimension.
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static ToleranceData fromStored(List<Stored> rows) {
        ToleranceData data = new ToleranceData();
        for (Stored row : rows) {
            data.entries.put(row.uuid(), new Entry(row.tolerance(), row.lastUse()));
        }
        return data;
    }

    private List<Stored> stored() {
        List<Stored> rows = new ArrayList<>();
        this.entries.forEach((uuid, entry) -> rows.add(new Stored(uuid, entry.tolerance, entry.lastUse)));
        return rows;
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
