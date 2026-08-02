package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.content.CannabisTier;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regresion: el secadero y el bong guardan la calidad cargada como
 * {@code ordinal() + 1} en una propiedad de bloque. Cuando se anhadio la calidad
 * legendary, esas propiedades se quedaron en 0..3 y cargar cualquier cosa
 * legendary reventaba el servidor con "Cannot set property leaf_type to 4".
 *
 * <p>Este test falla en cuanto se anhada una calidad nueva sin ampliar el rango.
 */
class TierPropertyRangeTest {

    @Test
    void dryingRackAcceptsEveryTier() {
        Collection<Integer> allowed = DryingRackBlock.LEAF_TYPE.getPossibleValues();
        for (CannabisTier tier : CannabisTier.values()) {
            int stored = tier.ordinal() + 1;
            assertTrue(allowed.contains(stored),
                    "leaf_type no admite " + stored + " para la calidad " + tier);
        }
    }

    @Test
    void bongAcceptsEveryTier() {
        Collection<Integer> allowed = BongBlock.CHARGE.getPossibleValues();
        for (CannabisTier tier : CannabisTier.values()) {
            int stored = tier.ordinal() + 1;
            assertTrue(allowed.contains(stored),
                    "charge no admite " + stored + " para la calidad " + tier);
        }
    }

    @Test
    void zeroMeansEmptyAndIsNotATier() {
        assertTrue(DryingRackBlock.LEAF_TYPE.getPossibleValues().contains(0));
        assertTrue(BongBlock.CHARGE.getPossibleValues().contains(0));
    }

    @Test
    void storedValuesMapBackToTheSameTier() {
        for (CannabisTier tier : CannabisTier.values()) {
            assertTrue(CannabisTier.byIndex(tier.ordinal()) == tier, tier.toString());
        }
    }
}
