package net.frank.mc3ver.gametest;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.frank.mc3ver.dragon.PearDragon;
import net.frank.mc3ver.dragon.PearDragonLogic;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

// Echte Eingaben: Spawn-Ei setzen, mit einer Birne anlocken und füttern, schlagen und gebissen werden.
// Screenshots pear_dragon_sitting und pear_dragon_flying unter build/run/clientGameTest/screenshots
public class PearDragonClientGameTest implements FabricClientGameTest {

    private static final int Y = 150;
    private static final String DRAGON = "@e[type=mc3ver:pear_dragon,limit=1]";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runCommand("gamerule advance_time false");
            game.getServer().runCommand("gamerule spawn_mobs false");
            game.getServer().runCommand("time set 6000");
            game.getServer().runCommand("difficulty easy");
            game.getServer().runCommand("fill -12 " + (Y - 1) + " -12 12 " + (Y - 1) + " 12 stone");
            game.getServer().runCommand("fill -12 " + Y + " -12 12 " + (Y + 8) + " 12 air");
            game.getServer().runCommand("gamemode survival @p");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 45");
            game.getConnection().waitForChunksRender();
            context.waitTicks(20);

            // 1. Spawn-Ei auf den Boden
            game.getServer().runCommand("item replace entity @p weapon.mainhand with mc3ver:pear_dragon_spawn_egg");
            context.waitTicks(5);
            context.getInput().pressKey(o -> o.keyUse);
            context.waitTicks(5);
            game.getServer().computeOnServer(PearDragonClientGameTest::dragon);

            context.runOnClient(client -> {
                if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
            });

            // 2. Aussehen: sitzend von der Seite, dann im Flug
            pose(
                    context,
                    game,
                    "NoAI:1b,NoGravity:0b,OnGround:1b",
                    "2.5 " + Y + " 0.5",
                    25,
                    0.0f,
                    "pear_dragon_sitting");
            pose(
                    context,
                    game,
                    "NoAI:1b,NoGravity:1b,OnGround:0b",
                    "3.5 " + (Y + 0.7) + " 0.5",
                    8,
                    1.0f,
                    "pear_dragon_flying");

            // 3. Eine Birne lockt ihn aus 9 Blöcken heran
            game.getServer().runCommand("tp " + DRAGON + " 9.5 " + Y + " 0.5");
            game.getServer().runCommand("item replace entity @p weapon.mainhand with mc3ver:pear 4");
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b,NoGravity:0b,Health:8f}");
            waitUntil(
                    context, game, "Birne lockt nicht", server -> dragon(server).distanceTo(player(server)) < 4);

            // 4. Füttern heilt und kostet eine Birne
            holdInFrontOfPlayer(context, game);
            context.getInput().pressKey(o -> o.keyUse);
            context.waitTicks(5);
            String fed = game.getServer()
                    .computeOnServer(server -> dragon(server).getHealth() + " Leben, "
                            + player(server).getMainHandItem().getCount() + " Birnen");
            check(fed.equals((8 + PearDragonLogic.PEAR_HEALING) + " Leben, 3 Birnen"), "Füttern: " + fed);

            // 5. Schlagen: er beißt zurück
            game.getServer().runCommand("item replace entity @p weapon.mainhand with air");
            context.waitTicks(20);
            context.getInput().pressKey(o -> o.keyAttack);
            context.waitTicks(2);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            waitUntil(
                    context,
                    game,
                    "Drache wehrt sich nicht",
                    server -> player(server).getHealth() < 20);

            // 6. Eine Birne besänftigt ihn
            game.getServer().runCommand("item replace entity @p weapon.mainhand with mc3ver:pear 4");
            holdInFrontOfPlayer(context, game);
            context.getInput().pressKey(o -> o.keyUse);
            context.waitTicks(5);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            context.waitTicks(40);
            boolean calm =
                    game.getServer().computeOnServer(server -> dragon(server).getTarget() == null);
            check(calm, "Drache ist nach der Birne noch wütend");
        }
    }

    private static void pose(
            ClientGameTestContext context,
            TestSingleplayerContext game,
            String nbt,
            String at,
            int pitch,
            float wingSpread,
            String name) {
        game.getServer().runCommand("tp " + DRAGON + " " + at + " 130 0");
        // Nach dem Teleport: /tp setzt OnGround immer auf true
        game.getServer().runCommand("data merge entity " + DRAGON + " {" + nbt + "}");
        game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 " + pitch);
        context.waitTicks(20);
        float shown = context.computeOnClient(client -> client.level
                .getEntitiesOfClass(
                        PearDragon.class, client.player.getBoundingBox().inflate(10))
                .getFirst()
                .wingSpread(1.0f));
        check(shown == wingSpread, name + ": Flügel " + shown + " statt " + wingSpread);
        context.takeScreenshot(name);
    }

    // Stillgehalten vor dem Spieler, damit der Klick trifft
    private static void holdInFrontOfPlayer(ClientGameTestContext context, TestSingleplayerContext game) {
        game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d]}");
        game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 32");
        game.getServer().runCommand("tp " + DRAGON + " 2.5 " + Y + " 0.5");
        context.waitTicks(10);
    }

    @FunctionalInterface
    private interface Condition {
        boolean test(MinecraftServer server);
    }

    private static void waitUntil(
            ClientGameTestContext context, TestSingleplayerContext game, String failure, Condition condition) {
        for (int i = 0; i < 40; i++) {
            context.waitTicks(10);
            if (game.getServer().computeOnServer(condition::test)) return;
        }
        throw new AssertionError(failure);
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static PearDragon dragon(MinecraftServer server) {
        List<PearDragon> dragons =
                server.overworld().getEntitiesOfClass(PearDragon.class, new AABB(-40, Y - 40, -40, 40, Y + 40, 40));
        check(dragons.size() == 1, "Erwartet ein Drache, gefunden " + dragons.size());
        return dragons.getFirst();
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
