package net.frank.mc3ver.dragon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.frank.mc3ver.grove.OldPearTreeLogic;
import org.junit.jupiter.api.Test;

class PearDragonLogicTest {

    @Test
    void aboutEveryFourthOldTreeHasADragon() {
        int trees = 0;
        int dragons = 0;
        for (int gx = -50; gx < 50; gx++) {
            for (int gz = -50; gz < 50; gz++) {
                trees++;
                if (PearDragonLogic.livesIn(OldPearTreeLogic.layoutSeed(4711L, gx, gz))) {
                    dragons++;
                }
            }
        }
        assertEquals(0.25, dragons / (double) trees, 0.02);
    }

    @Test
    void sameTreeAlwaysGivesTheSameAnswer() {
        for (long seed = 0; seed < 100; seed++) {
            assertEquals(PearDragonLogic.livesIn(seed), PearDragonLogic.livesIn(seed));
        }
    }

    @Test
    void growsWithEveryPearUntilFullyGrown() {
        assertEquals(1.0, PearDragonLogic.scale(-3));
        assertEquals(1.0, PearDragonLogic.scale(0));
        for (int pears = 1; pears <= PearDragonLogic.PEARS_TO_GROW; pears++) {
            assertTrue(PearDragonLogic.scale(pears) > PearDragonLogic.scale(pears - 1), "Birne " + pears);
        }
        assertEquals(PearDragonLogic.GROWN_SCALE, PearDragonLogic.scale(PearDragonLogic.PEARS_TO_GROW));
        assertEquals(PearDragonLogic.GROWN_SCALE, PearDragonLogic.scale(PearDragonLogic.PEARS_TO_GROW + 5));
    }

    @Test
    void healthAndDamageScaleLinearlyWithPears() {
        assertEquals(PearDragonLogic.BABY_MAX_HEALTH, PearDragonLogic.maxHealth(-1));
        assertEquals(PearDragonLogic.BABY_MAX_HEALTH, PearDragonLogic.maxHealth(0));
        assertEquals(42.0, PearDragonLogic.maxHealth(PearDragonLogic.PEARS_TO_GROW / 2), 1e-9);
        assertEquals(PearDragonLogic.GROWN_MAX_HEALTH, PearDragonLogic.maxHealth(PearDragonLogic.PEARS_TO_GROW));
        assertEquals(PearDragonLogic.GROWN_MAX_HEALTH, PearDragonLogic.maxHealth(PearDragonLogic.PEARS_TO_GROW + 5));

        assertEquals(PearDragonLogic.BABY_ATTACK_DAMAGE, PearDragonLogic.attackDamage(-1));
        assertEquals(PearDragonLogic.BABY_ATTACK_DAMAGE, PearDragonLogic.attackDamage(0));
        assertEquals(7.5, PearDragonLogic.attackDamage(PearDragonLogic.PEARS_TO_GROW / 2), 1e-9);
        assertEquals(PearDragonLogic.GROWN_ATTACK_DAMAGE, PearDragonLogic.attackDamage(PearDragonLogic.PEARS_TO_GROW));
        assertEquals(
                PearDragonLogic.GROWN_ATTACK_DAMAGE, PearDragonLogic.attackDamage(PearDragonLogic.PEARS_TO_GROW + 5));

        for (int pears = 1; pears <= PearDragonLogic.PEARS_TO_GROW; pears++) {
            assertTrue(PearDragonLogic.maxHealth(pears) > PearDragonLogic.maxHealth(pears - 1), "Leben Birne " + pears);
            assertTrue(
                    PearDragonLogic.attackDamage(pears) > PearDragonLogic.attackDamage(pears - 1),
                    "Schaden Birne " + pears);
        }
    }

    @Test
    void isGrownExactlyAfterTheLastPear() {
        assertFalse(PearDragonLogic.isGrown(PearDragonLogic.PEARS_TO_GROW - 1));
        assertTrue(PearDragonLogic.isGrown(PearDragonLogic.PEARS_TO_GROW));
    }

    @Test
    void growingTakesAFullStackOfPears() {
        assertFalse(PearDragonLogic.isGrown(63));
        assertTrue(PearDragonLogic.isGrown(64));
    }

    // Aus der Krone muss der Drache Angreifer am Stammfuß noch als in seinem Revier erkennen
    @Test
    void territoryReachesFromTheCrownToTheClearing() {
        int highest = OldPearTreeLogic.MAX_TRUNK_HEIGHT + 3;
        assertTrue(Math.hypot(highest, 20) < PearDragonLogic.TERRITORY_RADIUS);
    }

    @Test
    void guardsOwnerAgainstNewMonsterHitOnly() {
        assertTrue(PearDragonLogic.shouldGuardOwner(true, true, 120, 0));
        assertFalse(PearDragonLogic.shouldGuardOwner(false, true, 120, 0));
        assertFalse(PearDragonLogic.shouldGuardOwner(true, false, 120, 0));
        assertFalse(PearDragonLogic.shouldGuardOwner(true, true, 120, 120));
        assertTrue(PearDragonLogic.shouldGuardOwner(true, true, 145, 120));
    }
}
