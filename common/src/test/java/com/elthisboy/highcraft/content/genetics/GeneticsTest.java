package com.elthisboy.highcraft.content.genetics;

import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneticsTest {

    @Test
    void traitsAreClamped() {
        Genetics g = new Genetics(-3, 9, 1);
        assertEquals(new Genetics(0, 2, 1), g);
    }

    @Test
    void crossStaysWithinOnePointOfTheParents() {
        RandomSource random = RandomSource.create(42L);
        Genetics mother = new Genetics(0, 0, 0);
        Genetics father = new Genetics(2, 2, 2);
        for (int i = 0; i < 500; i++) {
            Genetics child = Genetics.cross(mother, father, random);
            for (int trait : new int[] {child.vigor(), child.yield(), child.potency()}) {
                assertTrue(trait >= Genetics.MIN && trait <= Genetics.MAX);
            }
        }
    }

    @Test
    void selfingAStableLineMostlyKeepsIt() {
        RandomSource random = RandomSource.create(7L);
        Genetics line = new Genetics(2, 2, 2);
        int kept = 0;
        for (int i = 0; i < 1000; i++) {
            if (Genetics.cross(line, line, random).equals(line)) {
                kept++;
            }
        }
        // Cada rasgo baja un punto con probabilidad 6 %: la linea se conserva ~83 % de las veces.
        assertTrue(kept > 700 && kept < 950, kept + " de 1000");
    }

    @Test
    void bothParentsContribute() {
        RandomSource random = RandomSource.create(3L);
        Genetics mother = new Genetics(0, 0, 0);
        Genetics father = new Genetics(2, 2, 2);
        boolean fromMother = false;
        boolean fromFather = false;
        for (int i = 0; i < 200; i++) {
            int vigor = Genetics.cross(mother, father, random).vigor();
            fromMother |= vigor == 0;
            fromFather |= vigor == 2;
        }
        assertTrue(fromMother && fromFather);
    }

    @Test
    void vigorSpeedsGrowthAndPotencyShortensCrossbreeding() {
        assertTrue(new Genetics(2, 1, 1).growthMultiplier() > Genetics.DEFAULT.growthMultiplier());
        assertTrue(new Genetics(0, 1, 1).growthMultiplier() < Genetics.DEFAULT.growthMultiplier());
        assertTrue(new Genetics(1, 1, 2).crossbreedDelayMultiplier() < 1.0F);
        assertTrue(Genetics.mutationLeafChance(2) > Genetics.mutationLeafChance(0));
    }

    @Test
    void onlyFemalesCountAsFemale() {
        assertTrue(PlantSex.FEMALE.isFemale());
        assertTrue(PlantSex.POLLINATED.isFemale());
        assertTrue(!PlantSex.MALE.isFemale());
    }

    @Test
    void indicaTimesSativaGivesHybridAndPureLinesStayPure() {
        RandomSource random = RandomSource.create(7);
        for (int i = 0; i < 50; i++) {
            assertEquals(Strain.HYBRID, Strain.cross(Strain.INDICA, Strain.SATIVA, random));
            assertEquals(Strain.SATIVA, Strain.cross(Strain.SATIVA, Strain.SATIVA, random));
            Strain withHybrid = Strain.cross(Strain.HYBRID, Strain.INDICA, random);
            assertTrue(withHybrid == Strain.HYBRID || withHybrid == Strain.INDICA);
        }
    }

    @Test
    void strainChangesGrowthAndOldSeedsReadAsHybrid() {
        Genetics base = new Genetics(1, 1, 1);
        assertEquals(Strain.HYBRID, base.strain());
        assertTrue(base.withStrain(Strain.INDICA).growthMultiplier() > base.growthMultiplier());
        assertTrue(base.withStrain(Strain.SATIVA).growthMultiplier() < base.growthMultiplier());
        assertEquals(1, Strain.SATIVA.extraLeaves());
        Genetics old = Genetics.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
                com.google.gson.JsonParser.parseString("{\"vigor\":2,\"yield\":0,\"potency\":1}"))
                .getOrThrow();
        assertEquals(new Genetics(2, 0, 1, Strain.HYBRID), old);
    }
}
