package com.elthisboy.highcraft.data;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.market.MarketIndex;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

/** El mercado del mundo: el dia que se calculo y la presion de cada calidad. */
public final class MarketData extends SavedData {

    public static final String FILE_ID = "highcraft_market";

    private long day = -1L;
    private final double[] pressure = new double[CannabisTier.values().length];

    public MarketData() {
        java.util.Arrays.fill(pressure, MarketIndex.MEAN);
    }

    public static final Codec<MarketData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.optionalFieldOf("day", -1L).forGetter(d -> d.day),
            Codec.DOUBLE.listOf().optionalFieldOf("pressure", List.of()).forGetter(MarketData::pressureList)
    ).apply(i, MarketData::fromStored));

    // Sin datafixer propio, como ToleranceData.
    private static final SavedDataType<MarketData> TYPE = new SavedDataType<>(
            com.elthisboy.highcraft.HighCraft.id(FILE_ID), MarketData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    public static MarketData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static MarketData fromStored(long day, List<Double> values) {
        MarketData data = new MarketData();
        data.day = day;
        for (int i = 0; i < Math.min(values.size(), data.pressure.length); i++) {
            data.pressure[i] = Math.clamp(values.get(i), MarketIndex.MIN, MarketIndex.MAX);
        }
        return data;
    }

    private List<Double> pressureList() {
        List<Double> values = new ArrayList<>();
        for (double value : pressure) {
            values.add(value);
        }
        return values;
    }

    public long day() {
        return day;
    }

    public double pressure(CannabisTier tier) {
        return pressure[tier.ordinal()];
    }

    public void setDay(long day) {
        this.day = day;
        setDirty();
    }

    public void setPressure(CannabisTier tier, double value) {
        pressure[tier.ordinal()] = Math.clamp(value, MarketIndex.MIN, MarketIndex.MAX);
        setDirty();
    }
}
