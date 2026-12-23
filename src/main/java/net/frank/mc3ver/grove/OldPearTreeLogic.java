package net.frank.mc3ver.grove;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

/**
 * Bauplan des Herzstücks: alter Birnbaum mit Wurzeln, Truhe und Bienenstöcken, kleiner See mit Quelle,
 * Moos und Pilze, Trittsteine. Liefert nur Positionen und Rollen; welcher Block eine Rolle füllt und wie
 * das Gelände angepasst wird, entscheidet die Struktur.
 *
 * <p>Koordinaten relativ zum Stamm: der 2×2-Stamm belegt x und z 0..1. y = 0 ist die erste Luftschicht über
 * dem Boden, y = -1 die Bodenoberfläche.
 */
public class OldPearTreeLogic {

    public static final int MIN_TRUNK_HEIGHT = 12;
    public static final int MAX_TRUNK_HEIGHT = 15;
    // Krone: lange Äste mit Laubwolken an den Enden; Laub reicht höchstens CROWN_DEPTH unter die Stammspitze
    public static final int MIN_BRANCHES = 5;
    public static final int MAX_BRANCHES = 7;
    public static final int MIN_BRANCH_LENGTH = 4;
    public static final int MAX_BRANCH_LENGTH = 6;
    public static final int BRANCH_DROP = 5;
    public static final int MIN_CLUSTER_RADIUS = 2;
    public static final int MAX_CLUSTER_RADIUS = 4;
    public static final double CLUSTER_HEIGHT = 1.6;
    public static final double EDGE_GAP = 0.45;
    public static final double INNER_GAP = 0.12;
    public static final int CROWN_DEPTH = 6;
    public static final int MIN_LAKE_RADIUS = 3;
    public static final int MAX_LAKE_RADIUS = 4;
    public static final int MIN_PATH_LENGTH = 8;
    public static final int MAX_PATH_LENGTH = 12;
    // Erster Trittstein knapp außerhalb der Wurzeln
    public static final int PATH_START = 6;
    public static final int GROUND_RADIUS = 5;
    // Abstand Stammmitte bis Seerand: außerhalb der Wurzeln (höchstens 5)
    public static final int LAKE_DISTANCE = 7;
    // Birnblüten wachsen auf freiem Boden im Ring zwischen Moos und BLOSSOM_RADIUS
    public static final int BLOSSOM_RADIUS = 9;
    public static final double BLOSSOM_CHANCE = 0.1;
    // Inschrift auf Augenhöhe: zweite Stammschicht
    public static final int CARVING_Y = 1;

    public enum Role {
        TRUNK,
        BRANCH,
        LEAVES,
        ROOT,
        BEEHIVE,
        CHEST,
        MOSS_BLOCK,
        MOSS_CARPET,
        MUSHROOM,
        WATER,
        CLAY,
        GRAVEL,
        LILY_PAD,
        SPRING_ROCK,
        SPRING_WATER,
        PATH,
        BLOSSOM,
        // Zwei Stammblöcke nebeneinander mit eingeritzter Inschrift, links und rechts aus Sicht des Betrachters
        CARVING_LEFT,
        CARVING_RIGHT
    }

    /** Was in die Rinde geritzt ist; jedes Herzstück zeigt eine der Inschriften. */
    public enum Carving implements StringRepresentable {
        ANNE,
        PETER,
        HEART;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public record Pos(int x, int y, int z) {
        Pos offset(int dx, int dy, int dz) {
            return new Pos(x + dx, y + dy, z + dz);
        }
    }

    /** Rolle mit Ausrichtung: Achse bei Ästen und Wurzeln, Blickrichtung bei Truhe und Bienenstock. */
    public record Part(Role role, Direction facing) {}

    public record Layout(int trunkHeight, int lakeRadius, Map<Pos, Part> parts) {
        public List<Pos> positionsOf(Role role) {
            List<Pos> result = new ArrayList<>();
            parts.forEach((pos, part) -> {
                if (part.role() == role) {
                    result.add(pos);
                }
            });
            return result;
        }

        public Role roleAt(Pos pos) {
            Part part = parts.get(pos);
            return part == null ? null : part.role();
        }
    }

    // Stammmitte in Blockkoordinaten: zwischen Block 0 und 1; Block i hat seine Mitte bei i + 0,5
    private static final double TRUNK_CENTER = 1.0;

    /** Spalte (x, z) relativ zum Stamm. */
    public record Column(int x, int z) {}

    /** Geländehöhe einer Spalte: erste Luftschicht über dem Boden, wie die Heightmap. */
    @FunctionalInterface
    public interface Ground {
        int surface(int x, int z);
    }

    /** Spalten des Sees samt Kiesrand; Wasser und Rand liegen auf einer gemeinsamen Höhe. */
    public static Set<Column> lakeColumns(Layout layout) {
        return columnsOf(layout, EnumSet.of(Role.WATER, Role.GRAVEL, Role.CLAY, Role.LILY_PAD));
    }

    public static Set<Column> springColumns(Layout layout) {
        return columnsOf(layout, EnumSet.of(Role.SPRING_ROCK, Role.SPRING_WATER));
    }

    /** Wasserspiegel auf der tiefsten Geländespalte: höheres Gelände wird abgetragen, nichts schwebt. */
    public static int lakeLevel(Set<Column> lake, Ground ground) {
        return lake.stream().mapToInt(c -> ground.surface(c.x(), c.z())).min().orElseThrow();
    }

    /** Fels steht auf seinem höchsten Geländepunkt, aber nie unter dem See, damit die Quelle hineinläuft. */
    public static int springLevel(Set<Column> rock, Ground ground, int lakeLevel) {
        int highest =
                rock.stream().mapToInt(c -> ground.surface(c.x(), c.z())).max().orElse(lakeLevel);
        return Math.max(highest, lakeLevel);
    }

    /** Erste Luftschicht über dem höchsten Block auf der Stammsäule (x = 0, z = 0). */
    public static int crownTop(Layout layout) {
        return layout.parts().keySet().stream()
                        .filter(pos -> pos.x() == 0 && pos.z() == 0)
                        .mapToInt(Pos::y)
                        .max()
                        .orElseThrow()
                + 1;
    }

    private static Set<Column> columnsOf(Layout layout, Set<Role> roles) {
        Set<Column> columns = new LinkedHashSet<>();
        layout.parts().forEach((pos, part) -> {
            if (roles.contains(part.role())) {
                columns.add(new Column(pos.x(), pos.z()));
            }
        });
        return columns;
    }

    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    /** Eigener Seed je Herz (Rasterpunkt aus {@link GroveShapeLogic}); legt Bauplan und Inschrift fest. */
    public static long layoutSeed(long worldSeed, int gridX, int gridZ) {
        return worldSeed ^ (gridX * 341_873_128_712L) ^ (gridZ * 132_897_987_541L);
    }

    public static Layout layout(long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        Map<Pos, Part> parts = new LinkedHashMap<>();
        int height = MIN_TRUNK_HEIGHT + random.nextInt(MAX_TRUNK_HEIGHT - MIN_TRUNK_HEIGHT + 1);
        double lakeAngle = random.nextDouble() * 2 * Math.PI;
        int lakeRadius = MIN_LAKE_RADIUS + random.nextInt(MAX_LAKE_RADIUS - MIN_LAKE_RADIUS + 1);

        placeTrunk(parts, height);
        List<Pos> branchEnds = placeBranches(parts, height, random);
        placeCrown(parts, height, branchEnds, random);
        placeRoots(parts, random);
        placeLake(parts, lakeAngle, lakeRadius, random);
        placeSpring(parts, lakeAngle, lakeRadius, random);
        placeChest(parts, random);
        placeBeehives(parts, height, random);
        placeGround(parts, random);
        placePath(parts, lakeAngle + Math.PI + (random.nextDouble() - 0.5) * Math.PI / 2, random);
        placeBlossoms(parts, random);
        placeCarving(parts, random);
        return new Layout(height, lakeRadius, Collections.unmodifiableMap(parts));
    }

    private static void placeTrunk(Map<Pos, Part> parts, int height) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x <= 1; x++) {
                for (int z = 0; z <= 1; z++) {
                    parts.put(new Pos(x, y, z), new Part(Role.TRUNK, Direction.UP));
                }
            }
        }
    }

    // Lange Äste, die schräg nach oben in alle Richtungen ausladen; an ihren Enden sitzen die Laubwolken
    private static List<Pos> placeBranches(Map<Pos, Part> parts, int height, SplittableRandom random) {
        List<Pos> ends = new ArrayList<>();
        int count = MIN_BRANCHES + random.nextInt(MAX_BRANCHES - MIN_BRANCHES + 1);
        double baseAngle = random.nextDouble() * 2 * Math.PI;
        for (int b = 0; b < count; b++) {
            double angle = baseAngle + b * 2 * Math.PI / count + (random.nextDouble() - 0.5) * 0.6;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            Direction axis = Math.abs(dx) > Math.abs(dz) ? Direction.EAST : Direction.SOUTH;
            int startY = height - BRANCH_DROP + random.nextInt(BRANCH_DROP - 1);
            int length = MIN_BRANCH_LENGTH + random.nextInt(MAX_BRANCH_LENGTH - MIN_BRANCH_LENGTH + 1);
            Pos end = null;
            for (int step = 1; step <= length; step++) {
                // Erste Schritte noch im Stamm; jede zweite Länge steigt der Ast um einen Block
                end = new Pos((int) Math.floor(TRUNK_CENTER + dx * (step + 0.5)), startY + step / 2, (int)
                        Math.floor(TRUNK_CENTER + dz * (step + 0.5)));
                parts.putIfAbsent(end, new Part(Role.BRANCH, axis));
            }
            ends.add(end);
        }
        return ends;
    }

    // Flache Laubwolken an den Astenden und auf der Stammspitze; am Wolkenrand fehlen viele Blätter, damit
    // die Krone licht wirkt und Himmel durchscheint
    private static void placeCrown(Map<Pos, Part> parts, int height, List<Pos> branchEnds, SplittableRandom random) {
        for (Pos end : branchEnds) {
            int radius = MIN_CLUSTER_RADIUS + random.nextInt(MAX_CLUSTER_RADIUS - MIN_CLUSTER_RADIUS + 1);
            placeLeafCluster(parts, end.x() + 0.5, end.y() + 1, end.z() + 0.5, radius, height, random);
        }
        placeLeafCluster(parts, TRUNK_CENTER, height, TRUNK_CENTER, MAX_CLUSTER_RADIUS, height, random);
    }

    private static void placeLeafCluster(
            Map<Pos, Part> parts, double cx, int cy, double cz, int radius, int height, SplittableRandom random) {
        for (int y = cy - 2; y <= cy + 2; y++) {
            if (y < height - CROWN_DEPTH) {
                continue;
            }
            for (int x = (int) Math.floor(cx) - radius; x <= (int) Math.floor(cx) + radius; x++) {
                for (int z = (int) Math.floor(cz) - radius; z <= (int) Math.floor(cz) + radius; z++) {
                    double e =
                            (sq(x + 0.5 - cx) + sq(z + 0.5 - cz)) / sq(radius + 0.5) + sq(y - cy) / sq(CLUSTER_HEIGHT);
                    double gap = e > 0.6 ? EDGE_GAP : INNER_GAP;
                    if (e <= 1 && random.nextDouble() >= gap) {
                        parts.putIfAbsent(new Pos(x, y, z), new Part(Role.LEAVES, Direction.UP));
                    }
                }
            }
        }
    }

    // Wurzeln laufen vom Stammfuß nach außen, jede von einem anderen Stammblock; das äußere Stück sinkt ein
    private static void placeRoots(Map<Pos, Part> parts, SplittableRandom random) {
        // 8 Startblöcke (4 Seiten × 2), gemischt; die ersten count werden Wurzeln
        int[] starts = {0, 1, 2, 3, 4, 5, 6, 7};
        for (int i = starts.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int tmp = starts[i];
            starts[i] = starts[j];
            starts[j] = tmp;
        }
        int count = 5 + random.nextInt(2);
        for (int r = 0; r < count; r++) {
            Direction side = SIDES[starts[r] / 2];
            Pos start = edgeOfTrunk(side, starts[r] % 2, 0);
            int length = 3 + random.nextInt(2);
            for (int i = 1; i <= length; i++) {
                int y = i == length ? -1 : 0;
                parts.putIfAbsent(
                        new Pos(start.x() + side.getStepX() * i, y, start.z() + side.getStepZ() * i),
                        new Part(Role.ROOT, side));
            }
        }
    }

    private static void placeLake(Map<Pos, Part> parts, double angle, int radius, SplittableRandom random) {
        double distance = LAKE_DISTANCE + radius;
        double cx = TRUNK_CENTER + Math.cos(angle) * distance;
        double cz = TRUNK_CENTER + Math.sin(angle) * distance;
        int reach = radius + 2;
        // Unregelmäßiger Rand: Radius je Richtung leicht verschoben
        double wobblePhase = random.nextDouble() * 2 * Math.PI;
        for (int x = (int) Math.floor(cx) - reach; x <= (int) Math.ceil(cx) + reach; x++) {
            for (int z = (int) Math.floor(cz) - reach; z <= (int) Math.ceil(cz) + reach; z++) {
                double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);
                double edge = radius + 0.4 * Math.sin(3 * Math.atan2(z + 0.5 - cz, x + 0.5 - cx) + wobblePhase);
                if (d <= edge) {
                    parts.put(new Pos(x, -1, z), new Part(Role.WATER, Direction.UP));
                    if (d <= edge - 1.5) {
                        parts.put(new Pos(x, -2, z), new Part(Role.WATER, Direction.UP));
                        parts.put(new Pos(x, -3, z), new Part(Role.CLAY, Direction.UP));
                    } else {
                        parts.put(new Pos(x, -2, z), new Part(Role.CLAY, Direction.UP));
                    }
                } else if (d <= edge + 1) {
                    parts.putIfAbsent(new Pos(x, -1, z), new Part(Role.GRAVEL, Direction.UP));
                }
            }
        }
        List<Pos> water = new ArrayList<>();
        parts.forEach((pos, part) -> {
            if (part.role() == Role.WATER && pos.y() == -1) {
                water.add(pos);
            }
        });
        int lilies = 2 + random.nextInt(3);
        for (int i = 0; i < lilies && !water.isEmpty(); i++) {
            Pos w = water.remove(random.nextInt(water.size()));
            parts.putIfAbsent(w.offset(0, 1, 0), new Part(Role.LILY_PAD, Direction.UP));
        }
    }

    // Felsbrocken auf der dem Baum abgewandten Seeseite, oben eine Quelle, die in den See läuft
    private static void placeSpring(Map<Pos, Part> parts, double angle, int lakeRadius, SplittableRandom random) {
        double distance = LAKE_DISTANCE + 2 * lakeRadius + 2.5;
        int rx = (int) Math.floor(TRUNK_CENTER + Math.cos(angle) * distance);
        int rz = (int) Math.floor(TRUNK_CENTER + Math.sin(angle) * distance);
        for (int x = rx - 1; x <= rx + 1; x++) {
            for (int z = rz - 1; z <= rz + 1; z++) {
                Pos ground = new Pos(x, 0, z);
                if (parts.get(ground) == null && (x == rx || z == rz || random.nextBoolean())) {
                    parts.put(ground, new Part(Role.SPRING_ROCK, Direction.UP));
                }
            }
        }
        parts.put(new Pos(rx, 0, rz), new Part(Role.SPRING_ROCK, Direction.UP));
        parts.put(new Pos(rx, 1, rz), new Part(Role.SPRING_ROCK, Direction.UP));
        // Quelle auf dem Felsstück zum See hin
        int towardX = (int) Math.round(-Math.cos(angle));
        int towardZ = (int) Math.round(-Math.sin(angle));
        Pos spring = new Pos(rx + towardX, 1, rz + towardZ);
        parts.put(spring.offset(0, -1, 0), new Part(Role.SPRING_ROCK, Direction.UP));
        parts.put(spring, new Part(Role.SPRING_WATER, Direction.UP));
    }

    // Truhe am Stammfuß, neben mindestens einer Wurzel, Blick nach außen
    private static void placeChest(Map<Pos, Part> parts, SplittableRandom random) {
        List<Pos> candidates = new ArrayList<>();
        List<Direction> facings = new ArrayList<>();
        for (Direction side : SIDES) {
            for (int along = 0; along <= 1; along++) {
                Pos pos = edgeOfTrunk(side, along, 0).offset(side.getStepX(), 0, side.getStepZ());
                if (parts.get(pos) == null && touchesRoot(parts, pos)) {
                    candidates.add(pos);
                    facings.add(side);
                }
            }
        }
        if (candidates.isEmpty()) {
            // Ohne Lücke zwischen Wurzeln: eine Wurzel weicht der Truhe
            Direction side = SIDES[random.nextInt(SIDES.length)];
            Pos pos = edgeOfTrunk(side, 0, 0).offset(side.getStepX(), 0, side.getStepZ());
            parts.put(pos, new Part(Role.CHEST, side));
            parts.put(
                    pos.offset(
                            side.getClockWise().getStepX(),
                            0,
                            side.getClockWise().getStepZ()),
                    new Part(Role.ROOT, side));
            return;
        }
        int pick = random.nextInt(candidates.size());
        parts.put(candidates.get(pick), new Part(Role.CHEST, facings.get(pick)));
    }

    // Bienenstöcke direkt unter der Krone am Stamm, je an einer anderen Seite; dort ist immer Platz,
    // und davor bleibt Luft, damit Bienen ein- und ausfliegen
    private static void placeBeehives(Map<Pos, Part> parts, int height, SplittableRandom random) {
        int count = 1 + random.nextInt(2);
        int first = random.nextInt(SIDES.length);
        for (int i = 0; i < count; i++) {
            Direction side = SIDES[(first + 2 * i) % SIDES.length];
            Pos hive = edgeOfTrunk(side, random.nextInt(2), height - CROWN_DEPTH - 1)
                    .offset(side.getStepX(), 0, side.getStepZ());
            parts.put(hive, new Part(Role.BEEHIVE, side));
        }
    }

    // Moos und Pilze rund um den Stamm, nur wo nichts anderes liegt
    private static void placeGround(Map<Pos, Part> parts, SplittableRandom random) {
        int mushrooms = 0;
        for (int x = -GROUND_RADIUS; x <= GROUND_RADIUS + 1; x++) {
            for (int z = -GROUND_RADIUS; z <= GROUND_RADIUS + 1; z++) {
                if (sq(x - 0.5) + sq(z - 0.5) > sq(GROUND_RADIUS)) {
                    continue;
                }
                Pos ground = new Pos(x, -1, z);
                Pos above = new Pos(x, 0, z);
                if (parts.get(ground) != null || parts.get(above) != null || random.nextDouble() < 0.45) {
                    continue;
                }
                parts.put(ground, new Part(Role.MOSS_BLOCK, Direction.UP));
                double roll = random.nextDouble();
                if (roll < 0.35) {
                    parts.put(above, new Part(Role.MOSS_CARPET, Direction.UP));
                } else if (roll < 0.45 && mushrooms < 5) {
                    parts.put(above, new Part(Role.MUSHROOM, Direction.UP));
                    mushrooms++;
                }
            }
        }
    }

    // Birnblüten außerhalb des Mooses, nur in Spalten, in denen am Boden nichts liegt (See, Fels, Pfad, Wurzeln)
    private static void placeBlossoms(Map<Pos, Part> parts, SplittableRandom random) {
        Set<Column> occupied = new LinkedHashSet<>();
        for (Pos pos : parts.keySet()) {
            if (pos.y() <= 0) {
                occupied.add(new Column(pos.x(), pos.z()));
            }
        }
        for (int x = -BLOSSOM_RADIUS; x <= BLOSSOM_RADIUS + 1; x++) {
            for (int z = -BLOSSOM_RADIUS; z <= BLOSSOM_RADIUS + 1; z++) {
                double d = Math.hypot(x - 0.5, z - 0.5);
                if (d <= GROUND_RADIUS || d > BLOSSOM_RADIUS || occupied.contains(new Column(x, z))) {
                    continue;
                }
                if (random.nextDouble() < BLOSSOM_CHANCE) {
                    parts.put(new Pos(x, 0, z), new Part(Role.BLOSSOM, Direction.UP));
                }
            }
        }
    }

    // Inschrift auf einer zufälligen Stammseite; links ist aus Sicht dessen, der davor steht
    private static void placeCarving(Map<Pos, Part> parts, SplittableRandom random) {
        Direction side = SIDES[random.nextInt(SIDES.length)];
        Direction left = side.getClockWise();
        int leftAlong = left.getStepX() + left.getStepZ() > 0 ? 1 : 0;
        parts.put(edgeOfTrunk(side, leftAlong, CARVING_Y), new Part(Role.CARVING_LEFT, side));
        parts.put(edgeOfTrunk(side, 1 - leftAlong, CARVING_Y), new Part(Role.CARVING_RIGHT, side));
    }

    public static Carving carving(long seed) {
        Carving[] all = Carving.values();
        return all[new SplittableRandom(seed ^ 0x5EED_CA12L).nextInt(all.length)];
    }

    // Trittsteine mit Lücken, von außen auf den Baum zu; nur auf freiem Boden
    private static void placePath(Map<Pos, Part> parts, double angle, SplittableRandom random) {
        int length = MIN_PATH_LENGTH + random.nextInt(MAX_PATH_LENGTH - MIN_PATH_LENGTH + 1);
        double dx = Math.cos(angle);
        double dz = Math.sin(angle);
        for (int step = 0; step < length; step++) {
            // Lücken nur dazwischen: erster und letzter Stein liegen immer, damit die Länge sichtbar bleibt
            if (step % 2 == 1 && step < length - 1 && random.nextBoolean()) {
                continue;
            }
            double d = PATH_START + step;
            Pos pos = new Pos((int) Math.floor(TRUNK_CENTER + dx * d), -1, (int) Math.floor(TRUNK_CENTER + dz * d));
            if (parts.get(pos) == null || parts.get(pos).role() == Role.MOSS_BLOCK) {
                parts.put(pos, new Part(Role.PATH, Direction.UP));
                parts.remove(pos.offset(0, 1, 0));
            }
        }
    }

    private static boolean touchesRoot(Map<Pos, Part> parts, Pos pos) {
        for (Direction side : SIDES) {
            if (roleAt(parts, pos.offset(side.getStepX(), 0, side.getStepZ())) == Role.ROOT) {
                return true;
            }
        }
        return false;
    }

    // Stammblock an der Seite {@code side}; along wählt einen der beiden Blöcke dieser Seite
    private static Pos edgeOfTrunk(Direction side, int along, int y) {
        return switch (side) {
            case NORTH -> new Pos(along, y, 0);
            case SOUTH -> new Pos(along, y, 1);
            case WEST -> new Pos(0, y, along);
            default -> new Pos(1, y, along);
        };
    }

    private static Role roleAt(Map<Pos, Part> parts, Pos pos) {
        Part part = parts.get(pos);
        return part == null ? null : part.role();
    }

    private static double sq(double v) {
        return v * v;
    }
}
