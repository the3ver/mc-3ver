package net.frank.mc3ver.gametest;

import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.frank.mc3ver.dragon.PearDragon;
import net.frank.mc3ver.dragon.PearDragonLogic;
import net.frank.mc3ver.gametest.OldPearTrees.OldTree;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Echte Welterzeugung: ein Drachenbaum hat genau einen Drachen, der in der Krone bleibt; ein anderer Baum hat keinen.
// Screenshots pear_dragon_crown und pear_dragon_tree unter build/run/clientGameTest/screenshots
public class PearDragonGroveClientGameTest implements FabricClientGameTest {

    private static final int SEARCH_STEP = 2000;
    private static final int MAX_RING = 5;
    private static final int WATCH_ROUNDS = 40;
    private static final int MAX_LOAD_TICKS = 2400;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder()
                .setUseConsistentSettings(false)
                .adjustSettings(creator -> creator.setSeed("mc3ver"))
                .create()) {
            game.getServer().runCommand("gamemode spectator @p");
            game.getServer().runCommand("gamerule advance_time false");
            game.getServer().runCommand("gamerule advance_weather false");
            game.getServer().runCommand("time set 6000");
            game.getServer().runCommand("weather clear");

            OldTree empty = find(game, tree -> !PearDragonLogic.livesIn(tree.layoutSeed()));
            OldTree home = find(game, tree -> PearDragonLogic.livesIn(tree.layoutSeed()));

            visit(context, game, empty);
            int strangers = game.getServer()
                    .computeOnServer(server -> dragons(server, empty.pos()).size());
            check(strangers == 0, "Baum ohne Drachen hat " + strangers + " Drachen: " + empty);

            visit(context, game, home);
            int residents = game.getServer()
                    .computeOnServer(server -> dragons(server, home.pos()).size());
            check(residents == 1, "Drachenbaum hat " + residents + " Drachen: " + home);

            // Ohne Spieler in 32 Blöcken ruhen Mobs, und Zuschauer zählen nicht: im Kreativmodus über der Krone stehen
            BlockPos stand = home.pos().above(30);
            game.getServer()
                    .runCommand(
                            "setblock " + stand.getX() + " " + (stand.getY() - 1) + " " + stand.getZ() + " barrier");
            game.getServer().runCommand("gamemode creative @p");

            double small = watch(context, game, home);
            check(small > 20, "Drache sitzt nur herum: " + small);

            // Ausgewachsen passt er noch in seinen Baum
            game.getServer()
                    .runCommand("data merge entity @e[type=mc3ver:pear_dragon,limit=1] {PearsEaten:"
                            + PearDragonLogic.PEARS_TO_GROW + "}");
            double grown = watch(context, game, home);
            System.out.println("[dragon] Baum " + home + ", geflogen klein " + small + ", ausgewachsen " + grown);
            check(grown > 10, "Ausgewachsener Drache sitzt nur herum: " + grown);

            context.runOnClient(client -> {
                if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
            });
            game.getServer().runCommand("gamemode spectator @p");
            game.getServer().runCommand("tick freeze");
            shoot(context, game, "^3 ^2 ^5", "pear_dragon_crown");
            shoot(context, game, "~8 ~8 ~8", "pear_dragon_tree");
        }
    }

    // Beobachtet den Drachen in seiner Krone und liefert die geflogene Strecke
    private static double watch(ClientGameTestContext context, TestSingleplayerContext game, OldTree home) {
        Vec3 last = position(game, home);
        double flown = 0;
        for (int i = 0; i < WATCH_ROUNDS; i++) {
            context.waitTicks(20);
            Vec3 now = position(game, home);
            flown += now.distanceTo(last);
            last = now;
            game.getServer().runOnServer(server -> checkPerch(server, home));
            double height = now.y - home.pos().getY();
            double away =
                    Math.hypot(now.x - home.pos().getX(), now.z - home.pos().getZ());
            check(height > 4 && away < 14, "Drache verlässt die Krone: Höhe " + height + ", Abstand " + away);
        }
        return flown;
    }

    private static OldTree find(TestSingleplayerContext game, Predicate<OldTree> wanted) {
        return game.getServer().computeOnServer(server -> {
            ServerLevel level = server.overworld();
            for (int ring = 0; ring <= MAX_RING; ring++) {
                for (int gx = -ring; gx <= ring; gx++) {
                    for (int gz = -ring; gz <= ring; gz++) {
                        if (Math.max(Math.abs(gx), Math.abs(gz)) != ring) continue;
                        OldTree tree = OldPearTrees.nearest(level, gx * SEARCH_STEP, gz * SEARCH_STEP)
                                .filter(wanted)
                                .orElse(null);
                        if (tree != null) return tree;
                    }
                }
            }
            throw new AssertionError("Kein passender alter Birnbaum gefunden");
        });
    }

    private static void visit(ClientGameTestContext context, TestSingleplayerContext game, OldTree tree) {
        BlockPos pos = tree.pos();
        // Blick in den Himmel: das Rendern der Krone bremst den Test sonst auf ein Mehrfaches
        game.getServer().runCommand("tp @p " + pos.getX() + " " + (pos.getY() + 30) + " " + pos.getZ() + " 0 -90");
        game.getConnection().waitForChunksRender();
        // waitForChunksRender kennt nur Chunks, die der Client schon hat; auf langsamen Rechnern fehlt der Baum noch
        int waited = 0;
        while (!game.getServer().computeOnServer(server -> entitiesLoaded(server, pos))) {
            check(waited < MAX_LOAD_TICKS, "Chunks am Baum laden nicht: " + tree);
            context.waitTicks(10);
            waited += 10;
        }
        System.out.println("[dragon] Chunks am Baum nach " + waited + " Ticks geladen");
        context.waitTicks(40);
    }

    private static boolean entitiesLoaded(MinecraftServer server, BlockPos tree) {
        return ChunkPos.rangeClosed(ChunkPos.containing(tree), 1)
                .allMatch(chunk -> server.overworld().areEntitiesLoaded(chunk.pack()));
    }

    private static void shoot(ClientGameTestContext context, TestSingleplayerContext game, String from, String name) {
        game.getServer()
                .runCommand("execute at @e[type=mc3ver:pear_dragon,limit=1,sort=nearest] rotated ~ 0 run tp @p " + from
                        + " facing entity @e[type=mc3ver:pear_dragon,limit=1,sort=nearest] eyes");
        game.getConnection().waitForChunksRender();
        context.waitTicks(20);
        context.takeScreenshot(name);
    }

    // Sitzt er, dann auf Laub oder Holz, nicht im Wasser oder auf dem Boden
    private static void checkPerch(MinecraftServer server, OldTree tree) {
        PearDragon dragon = dragons(server, tree.pos()).getFirst();
        BlockState below = dragon.getBlockStateOn();
        check(!dragon.isInWater(), "Drache sitzt im Wasser");
        check(
                !dragon.onGround() || below.is(BlockTags.LEAVES) || below.is(BlockTags.LOGS),
                "Drache sitzt auf " + below);
    }

    private static Vec3 position(TestSingleplayerContext game, OldTree tree) {
        return game.getServer().computeOnServer(server -> {
            List<PearDragon> dragons = dragons(server, tree.pos());
            check(dragons.size() == 1, "Drache verschwunden");
            return dragons.getFirst().position();
        });
    }

    private static List<PearDragon> dragons(MinecraftServer server, BlockPos tree) {
        return server.overworld().getEntitiesOfClass(PearDragon.class, new AABB(tree).inflate(48));
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
