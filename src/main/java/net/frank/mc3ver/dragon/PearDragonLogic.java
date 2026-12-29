package net.frank.mc3ver.dragon;

import java.util.SplittableRandom;

/** Welcher alte Birnbaum einen Drachen beherbergt und wie weit dieser sich von der Krone entfernt. */
public final class PearDragonLogic {

    // Alte Birnbäume stehen nur in großen Hainen; davon hat im Schnitt jeder vierte einen Drachen
    public static final int TREES_PER_DRAGON = 4;
    // Bis hierhin verteidigt sich der Drache; reicht vom Wipfel (höchstens 17 über dem Boden) bis auf die Lichtung
    public static final int TERRITORY_RADIUS = 32;
    // Sitzplätze: Krone aus Ästen (bis 6) und Laubwolken (bis 4), CROWN_DEPTH unter der Stammspitze
    public static final int PERCH_RADIUS = 9;
    public static final int PERCH_ABOVE = 4;
    public static final int PERCH_BELOW = 8;
    public static final float PEAR_HEALING = 4.0f;

    // Ein voller Stapel Birnen macht aus dem kleinen Drachen ein Reittier
    public static final int PEARS_TO_GROW = 64;
    public static final double GROWN_SCALE = 2.5;
    public static final double BABY_MAX_HEALTH = 24.0;
    public static final double GROWN_MAX_HEALTH = 60.0;
    public static final double BABY_ATTACK_DAMAGE = 5.0;
    public static final double GROWN_ATTACK_DAMAGE = 10.0;
    // Nach dem Absteigen bleibt er in diesem Umkreis
    public static final int PARKING_RADIUS = 12;
    // Je Tick; mit dem Luftwiderstand von 9 % ergibt das im Dauerflug 0,5 Blöcke je Tick, also 10 je Sekunde
    public static final float RIDE_ACCELERATION = 0.045f;

    private static final long SALT = 0xD8A6_0EA7L;

    private PearDragonLogic() {}

    public static boolean isGrown(int pearsEaten) {
        return pearsEaten >= PEARS_TO_GROW;
    }

    private static double interpolate(int pearsEaten, double start, double end) {
        int counted = Math.clamp(pearsEaten, 0, PEARS_TO_GROW);
        return start + (end - start) * counted / PEARS_TO_GROW;
    }

    /** Größe gegenüber dem Drachen aus der Krone; wächst mit jeder Birne gleichmäßig bis GROWN_SCALE. */
    public static double scale(int pearsEaten) {
        return interpolate(pearsEaten, 1.0, GROWN_SCALE);
    }

    /** Maximale Lebenspunkte; wachsen mit jeder Birne gleichmäßig bis GROWN_MAX_HEALTH. */
    public static double maxHealth(int pearsEaten) {
        return interpolate(pearsEaten, BABY_MAX_HEALTH, GROWN_MAX_HEALTH);
    }

    /** Angriffsschaden; wächst mit jeder Birne gleichmäßig bis GROWN_ATTACK_DAMAGE. */
    public static double attackDamage(int pearsEaten) {
        return interpolate(pearsEaten, BABY_ATTACK_DAMAGE, GROWN_ATTACK_DAMAGE);
    }

    /** Fest je Baum, damit derselbe Weltseed immer dieselben Drachenbäume hat. */
    public static boolean livesIn(long layoutSeed) {
        return new SplittableRandom(layoutSeed ^ SALT).nextInt(TREES_PER_DRAGON) == 0;
    }

    /**
     * Entscheidet, ob der Drache einen Treffer am Besitzer vergelten soll: nur mit Besitzer, nur gegen Monster und
     * nicht erneut wegen desselben Treffers.
     */
    public static boolean shouldGuardOwner(
            boolean hasOwner, boolean attackerIsMonster, int hurtTimestamp, int lastHandledTimestamp) {
        return hasOwner && attackerIsMonster && hurtTimestamp != lastHandledTimestamp;
    }
}
