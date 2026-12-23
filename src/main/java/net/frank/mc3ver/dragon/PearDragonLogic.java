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

    private static final long SALT = 0xD8A6_0EA7L;

    private PearDragonLogic() {}

    /** Fest je Baum, damit derselbe Weltseed immer dieselben Drachenbäume hat. */
    public static boolean livesIn(long layoutSeed) {
        return new SplittableRandom(layoutSeed ^ SALT).nextInt(TREES_PER_DRAGON) == 0;
    }
}
