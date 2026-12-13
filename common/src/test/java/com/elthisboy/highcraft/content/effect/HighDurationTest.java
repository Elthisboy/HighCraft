package com.elthisboy.highcraft.content.effect;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HighDurationTest {

    private HighCraftConfig config;

    @BeforeEach
    void setUp(@TempDir Path dir) {
        HighCraftConfig.load(dir);
        config = HighCraftConfig.get();
    }

    @Test
    void noToleranceKeepsTheFullHigh() {
        assertEquals(1200, CannabisEffects.highDuration(1200, 0, false, config));
    }

    @Test
    void tolerancePenaltyIsAPercentage() {
        int normal = CannabisEffects.highDuration(CannabisTier.NORMAL.smokeDuration(), 5, false, config);
        int legendary = CannabisEffects.highDuration(CannabisTier.LEGENDARY.smokeDuration(), 5, false, config);
        // 5 puntos a 6 % = 30 % menos, en las dos calidades por igual.
        assertEquals(840, normal);
        assertEquals(1680, legendary);
    }

    @Test
    void maxToleranceStillLeavesSomeHigh() {
        int duration = CannabisEffects.highDuration(CannabisTier.NORMAL.smokeDuration(), config.maxTolerance,
                false, config);
        assertTrue(duration >= config.minHighDuration && duration < CannabisTier.NORMAL.smokeDuration() / 2,
                String.valueOf(duration));
    }

    @Test
    void filterShortensTheHigh() {
        assertTrue(CannabisEffects.highDuration(1200, 0, true, config)
                < CannabisEffects.highDuration(1200, 0, false, config));
    }
}
