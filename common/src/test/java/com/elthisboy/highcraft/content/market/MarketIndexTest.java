package com.elthisboy.highcraft.content.market;

import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketIndexTest {

    @Test
    void pressureStaysInRange() {
        RandomSource random = RandomSource.create(11L);
        double pressure = MarketIndex.MEAN;
        for (int day = 0; day < 5000; day++) {
            pressure = MarketIndex.step(pressure, random);
            assertTrue(pressure >= MarketIndex.MIN && pressure <= MarketIndex.MAX, "dia " + day + ": " + pressure);
        }
    }

    @Test
    void pressureMovesAndAveragesNearTheMean() {
        RandomSource random = RandomSource.create(5L);
        double pressure = MarketIndex.MAX;
        double sum = 0.0D;
        double low = 1.0D;
        double high = 0.0D;
        int days = 2000;
        for (int day = 0; day < days; day++) {
            pressure = MarketIndex.step(pressure, random);
            sum += pressure;
            low = Math.min(low, pressure);
            high = Math.max(high, pressure);
        }
        double average = sum / days;
        assertTrue(Math.abs(average - MarketIndex.MEAN) < 0.05D, "media " + average);
        assertTrue(high - low > 0.15D, "rango " + low + ".." + high);
    }

    @Test
    void demandMatchesVanillaPriceFormula() {
        // Vanilla: extra = floor(base * demanda * multiplicador).
        float multiplier = 0.05F;
        int demand = MarketIndex.demandFor(0.4D, multiplier);
        assertEquals(8, demand);
        assertEquals(4, (int) Math.floor(10 * demand * multiplier));
        assertEquals(0, MarketIndex.demandFor(0.4D, 0.0F));
        assertEquals(0, MarketIndex.demandFor(-1.0D, multiplier));
    }
}
