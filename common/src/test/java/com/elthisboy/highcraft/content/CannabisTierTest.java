package com.elthisboy.highcraft.content;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CannabisTierTest {

    @Test
    void idsMatchTheExpectedNaming() {
        assertEquals("marijuana_leaves", CannabisTier.NORMAL.id("marijuana_leaves"));
        assertEquals("premium_marijuana_leaves", CannabisTier.PREMIUM.id("marijuana_leaves"));
        assertEquals("legendary_dried_marijuana", CannabisTier.LEGENDARY.id("dried_marijuana"));
    }

    @Test
    void normalJointKeepsItsLegacyId() {
        // Los mundos antiguos tienen highcraft:weed_joint, no highcraft:joint.
        assertEquals("weed_joint", CannabisTier.NORMAL.jointId());
        assertEquals("primo_joint", CannabisTier.PRIMO.jointId());
    }

    @Test
    void nextWalksUpAndStopsAtTheTop() {
        assertSame(CannabisTier.PREMIUM, CannabisTier.NORMAL.next());
        assertSame(CannabisTier.LEGENDARY, CannabisTier.PRIMO.next());
        assertSame(CannabisTier.LEGENDARY, CannabisTier.LEGENDARY.next());
    }

    @Test
    void onlyTheLastTierIsMax() {
        assertFalse(CannabisTier.NORMAL.isMax());
        assertFalse(CannabisTier.PRIMO.isMax());
        assertTrue(CannabisTier.LEGENDARY.isMax());
    }

    @Test
    void byIndexClampsInsteadOfThrowing() {
        // El indice viene de una propiedad de bloque; un mundo corrupto no deberia
        // reventar el juego.
        assertSame(CannabisTier.NORMAL, CannabisTier.byIndex(-5));
        assertSame(CannabisTier.PRIMO, CannabisTier.byIndex(2));
        assertSame(CannabisTier.LEGENDARY, CannabisTier.byIndex(99));
    }

    @Test
    void byAmplifierFallsBackToNormal() {
        assertSame(CannabisTier.PREMIUM, CannabisTier.byAmplifier(1));
        assertSame(CannabisTier.NORMAL, CannabisTier.byAmplifier(42));
    }

    @Test
    void betterQualityMeansLongerAndStronger() {
        CannabisTier[] tiers = CannabisTier.values();
        for (int i = 1; i < tiers.length; i++) {
            CannabisTier worse = tiers[i - 1];
            CannabisTier better = tiers[i];
            assertTrue(better.amplifier() > worse.amplifier(),
                    better + " deberia tener mas amplificador que " + worse);
            assertTrue(better.smokeDuration() > worse.smokeDuration(),
                    better + " deberia durar mas fumado que " + worse);
            assertTrue(better.edibleDuration() > worse.edibleDuration(),
                    better + " deberia durar mas comido que " + worse);
            assertTrue(better.smeltExperience() > worse.smeltExperience(),
                    better + " deberia dar mas experiencia que " + worse);
        }
    }

    @Test
    void eatingLastsLongerThanSmokingAndBongIsWeakest() {
        for (CannabisTier tier : CannabisTier.values()) {
            assertTrue(tier.edibleDuration() > tier.smokeDuration(), tier.toString());
            assertTrue(tier.bongDuration() < tier.smokeDuration(), tier.toString());
        }
    }
}
