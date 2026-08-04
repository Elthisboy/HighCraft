package com.elthisboy.highcraft.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HighCraftConfigTest {

    private static final String FILE = "highcraft.json";

    @Test
    void writesTheFileWithDefaultsWhenItDoesNotExist(@TempDir Path dir) {
        HighCraftConfig.load(dir);

        assertTrue(Files.exists(dir.resolve(FILE)));
        assertEquals(10, HighCraftConfig.get().maxTolerance);
    }

    @Test
    void readsBackWhatTheUserWrote(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(FILE), "{\"maxTolerance\": 4, \"bongRadius\": 8.0}");

        HighCraftConfig.load(dir);

        assertEquals(4, HighCraftConfig.get().maxTolerance);
        assertEquals(8.0D, HighCraftConfig.get().bongRadius);
    }

    @Test
    void clampsValuesThatWouldBreakTheGame(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(FILE),
                "{\"maxTolerance\": 5000, \"bongRadius\": -3.0, \"growLampInterval\": 0,"
                        + " \"crossbreedDelayTicks\": 0, \"minHighDuration\": 1}");

        HighCraftConfig.load(dir);
        HighCraftConfig config = HighCraftConfig.get();

        assertEquals(100, config.maxTolerance);
        assertEquals(0.0D, config.bongRadius);
        assertEquals(1, config.growLampInterval);
        assertEquals(20, config.crossbreedDelayTicks);
        assertEquals(20, config.minHighDuration);
    }

    @Test
    void heavyThresholdNeverExceedsTheMaximum(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(FILE),
                "{\"maxTolerance\": 3, \"heavyToleranceThreshold\": 99}");

        HighCraftConfig.load(dir);

        assertEquals(3, HighCraftConfig.get().heavyToleranceThreshold);
    }

    @Test
    void survivesACorruptFile(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(FILE), "esto no es json {{{");

        HighCraftConfig.load(dir);

        // Vuelve a los valores por defecto en vez de tumbar el arranque del mod.
        assertEquals(10, HighCraftConfig.get().maxTolerance);
    }
}
