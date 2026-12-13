package com.elthisboy.highcraft.data;

import com.elthisboy.highcraft.config.HighCraftConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * La tolerancia era el bug mas gordo de la version original (no persistia nada),
 * asi que conviene tenerla cubierta.
 */
class ToleranceDataTest {

    private static final UUID PLAYER = UUID.nameUUIDFromBytes("jugador".getBytes());

    private ToleranceData data;
    private int maxTolerance;
    private long decayTicks;

    @BeforeEach
    void setUp(@TempDir Path configDir) {
        HighCraftConfig.load(configDir);
        this.maxTolerance = HighCraftConfig.get().maxTolerance;
        this.decayTicks = HighCraftConfig.get().toleranceDecayTicks;
        this.data = new ToleranceData();
    }

    @Test
    void startsAtZeroForUnknownPlayers() {
        assertEquals(0, data.getTolerance(PLAYER, 0L));
    }

    @Test
    void incrementsOneStepPerUse() {
        data.increment(PLAYER, 100L);
        data.increment(PLAYER, 200L);
        assertEquals(2, data.getTolerance(PLAYER, 200L));
    }

    @Test
    void neverGoesOverTheConfiguredMaximum() {
        for (int i = 0; i < maxTolerance + 10; i++) {
            data.increment(PLAYER, 10L);
        }
        assertEquals(maxTolerance, data.getTolerance(PLAYER, 10L));
    }

    @Test
    void losesOnePointPerPeriodWithoutSmoking() {
        data.setTolerance(PLAYER, 5, 0L);
        assertEquals(5, data.getTolerance(PLAYER, decayTicks - 1));
        assertEquals(4, data.getTolerance(PLAYER, decayTicks));
        assertEquals(2, data.getTolerance(PLAYER, decayTicks * 3));
    }

    @Test
    void lookingMidPeriodDoesNotResetTheCount() {
        data.setTolerance(PLAYER, 5, 0L);
        assertEquals(4, data.getTolerance(PLAYER, decayTicks + decayTicks / 2));
        assertEquals(3, data.getTolerance(PLAYER, decayTicks * 2));
    }

    @Test
    void bongAddsMoreThanOnePoint() {
        data.increment(PLAYER, 0L, 2);
        assertEquals(2, data.getTolerance(PLAYER, 0L));
    }

    @Test
    void decayNeverGoesNegative() {
        data.setTolerance(PLAYER, 2, 0L);
        assertEquals(0, data.getTolerance(PLAYER, decayTicks * 100));
    }

    @Test
    void decayIsAppliedBeforeIncrementing() {
        data.setTolerance(PLAYER, 4, 0L);
        // Pasa un periodo entero y entonces fuma: 4 - 1 + 1 = 4.
        data.increment(PLAYER, decayTicks);
        assertEquals(4, data.getTolerance(PLAYER, decayTicks));
    }

    @Test
    void setToleranceClampsToTheAllowedRange() {
        data.setTolerance(PLAYER, -3, 0L);
        assertEquals(0, data.getTolerance(PLAYER, 0L));

        data.setTolerance(PLAYER, maxTolerance + 50, 0L);
        assertEquals(maxTolerance, data.getTolerance(PLAYER, 0L));
    }

    @Test
    void playersAreTrackedSeparately() {
        UUID other = UUID.nameUUIDFromBytes("otro".getBytes());
        data.increment(PLAYER, 0L);
        data.increment(PLAYER, 0L);
        data.increment(other, 0L);

        assertEquals(2, data.getTolerance(PLAYER, 0L));
        assertEquals(1, data.getTolerance(other, 0L));
    }
}
