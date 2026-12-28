package net.frank.mc3ver.gametest;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.frank.mc3ver.dragon.PearDragon;
import net.frank.mc3ver.dragon.PearDragonLogic;
import net.minecraft.client.CameraType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Echte Eingaben: großfüttern, Besitz, satteln, färben, aufsteigen, fliegen, absteigen, Sattel abscheren.
// Screenshots pear_dragon_grown, _grown_wings, _dyed, _owned und _ridden unter build/run/clientGameTest/screenshots
public class PearDragonRideClientGameTest implements FabricClientGameTest {

    private static final int Y = 150;
    private static final UUID STRANGER = new UUID(1, 2);
    private static final String DRAGON = "@e[type=mc3ver:pear_dragon,limit=1]";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runCommand("gamerule advance_time false");
            game.getServer().runCommand("gamerule spawn_mobs false");
            game.getServer().runCommand("time set 6000");
            game.getServer().runCommand("fill -20 " + (Y - 1) + " -20 20 " + (Y - 1) + " 20 stone");
            game.getServer().runCommand("fill -20 " + Y + " -20 20 " + (Y + 12) + " 20 air");
            game.getServer().runCommand("gamemode survival @p");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 20");
            game.getServer().runCommand("summon mc3ver:pear_dragon 3 " + Y + " 0.5 {NoAI:1b,Rotation:[130f,0f]}");
            game.getConnection().waitForChunksRender();
            context.waitTicks(20);

            // 1. Klein nimmt er keinen Sattel
            hold(context, game, "saddle");
            use(context);
            check(!read(game, PearDragonRideClientGameTest::saddled), "Kleiner Drache ließ sich satteln");

            hold(context, game, "blue_dye");
            use(context);
            check(read(game, server -> dragon(server).getDye() == null), "Kleiner Drache ließ sich färben");

            // 2. Jede Birne lässt ihn wachsen
            hold(context, game, "mc3ver:pear " + PearDragonLogic.PEARS_TO_GROW);
            for (int pear = 1; pear <= PearDragonLogic.PEARS_TO_GROW; pear++) {
                use(context);
                double expected = PearDragonLogic.scale(pear);
                double scale = read(game, server -> (double) dragon(server).getScale());
                check(Math.abs(scale - expected) < 0.01, "Birne " + pear + ": Größe " + scale + " statt " + expected);
            }
            float shown = context.computeOnClient(client -> client.level
                    .getEntitiesOfClass(
                            PearDragon.class, client.player.getBoundingBox().inflate(10))
                    .getFirst()
                    .getBbWidth());
            check(Math.abs(shown - 0.8f * PearDragonLogic.GROWN_SCALE) < 0.01, "Breite im Client: " + shown);

            // Die letzte Birne macht den Spieler zum Besitzer. Ein fremder Besitzer steht hier für den zweiten Spieler
            check(read(game, PearDragonRideClientGameTest::ownedByPlayer), "Großgefüttert, aber kein Besitzer");
            setOwner(game, STRANGER);
            hold(context, game, "saddle");
            use(context);
            check(!read(game, PearDragonRideClientGameTest::saddled), "Fremder Drache ließ sich satteln");
            setOwner(game, playerId(game));

            // 3. Satteln
            use(context);
            check(read(game, PearDragonRideClientGameTest::saddled), "Sattel sitzt nicht");
            game.getServer().runCommand("data merge entity " + DRAGON + " {OnGround:1b}");
            game.getServer().runCommand("tp @p -1.5 " + Y + " 0.5 -90 5");
            context.waitTicks(10);
            context.takeScreenshot("pear_dragon_grown");
            game.getServer().runCommand("data merge entity " + DRAGON + " {OnGround:0b}");
            game.getServer().runCommand("tp @p -3.5 " + Y + " 0.5 -90 -5");
            context.waitTicks(10);
            context.takeScreenshot("pear_dragon_grown_wings");

            // Färben kostet einen Farbstoff; data merge speichert und lädt den Drachen dabei einmal komplett
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 5");
            hold(context, game, "blue_dye 2");
            use(context);
            game.getServer().runCommand("data merge entity " + DRAGON + " {OnGround:0b}");
            String dyed = read(
                    game,
                    server -> dragon(server).getDye() + ", "
                            + player(server).getMainHandItem().getCount() + " übrig, Sattel " + saddled(server));
            check(dyed.equals("blue, 1 übrig, Sattel true"), "Färben: " + dyed);
            hold(context, game, "air");
            game.getServer().runCommand("gamemode spectator @p");
            game.getServer().runCommand("tp @p -0.5 " + (Y + 3.5) + " 3.5 facing entity " + DRAGON);
            context.waitTicks(10);
            context.takeScreenshot("pear_dragon_dyed");
            game.getServer().runCommand("gamemode survival @p");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 5");

            // Fremder Drache: nicht färben, nicht scheren, nicht aufsteigen; eine Birne heilt ihn, ändert den Besitz
            // nicht
            setOwner(game, STRANGER);
            hold(context, game, "red_dye");
            use(context);
            hold(context, game, "shears");
            use(context);
            hold(context, game, "air");
            use(context);
            context.takeScreenshot("pear_dragon_owned");
            String foreign = read(
                    game,
                    server -> dragon(server).getDye() + ", Sattel " + saddled(server) + ", Reiter "
                            + dragon(server).isVehicle());
            check(foreign.equals("blue, Sattel true, Reiter false"), "Fremder Drache: " + foreign);
            game.getServer().runCommand("data merge entity " + DRAGON + " {Health:5f}");
            hold(context, game, "mc3ver:pear");
            use(context);
            check(read(game, server -> dragon(server).getHealth() > 8), "Birne heilt den fremden Drachen nicht");
            check(!read(game, PearDragonRideClientGameTest::ownedByPlayer), "Birne stiehlt den Drachen");
            setOwner(game, playerId(game));

            // 4. Aufsteigen und losfliegen: erst schräg nach oben, dann geradeaus
            hold(context, game, "air");
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            use(context);
            check(read(game, server -> player(server).getVehicle() == dragon(server)), "Aufsteigen klappt nicht");
            Vec3 start = read(game, server -> dragon(server).position());
            look(context, -30);
            context.getInput().holdKeyFor(o -> o.keyUp, 40);
            Vec3 high = read(game, server -> dragon(server).position());
            check(high.y - start.y > 5, "Steigt nicht: " + start + " -> " + high);
            look(context, 0);
            context.runOnClient(client -> {
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                client.options.fov().set(40);
            });
            context.getInput().holdKey(o -> o.keyUp);
            context.waitTicks(30);
            context.takeScreenshot("pear_dragon_ridden");
            context.waitTicks(10);
            context.getInput().releaseKey(o -> o.keyUp);
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            context.waitTicks(40);
            Vec3 far = read(game, server -> dragon(server).position());
            check(far.x - high.x > 12, "Fliegt nicht vorwärts: " + high + " -> " + far);
            check(Math.abs(far.y - high.y) < 3, "Hält die Höhe nicht: " + high + " -> " + far);

            // 5. Springen steigt
            context.getInput().holdKeyFor(o -> o.keyJump, 20);
            double risen = read(game, server -> dragon(server).getY()) - far.y;
            check(risen > 2, "Springen steigt nicht: " + risen);
            System.out.println("[dragon] Flug " + start + " -> " + high + " -> " + far + ", Sprung +" + risen);

            // 6. Zurück auf die Plattform, absteigen: er bleibt in der Nähe
            game.getServer().runCommand("tp " + DRAGON + " 0.5 " + Y + " 0.5");
            context.waitTicks(10);
            context.getInput().holdKeyFor(o -> o.keyShift, 5);
            context.waitTicks(5);
            check(read(game, server -> player(server).getVehicle() == null), "Absteigen klappt nicht");
            context.waitTicks(300);
            double strayed = read(game, server -> dragon(server).position().distanceTo(new Vec3(0.5, Y, 0.5)));
            check(strayed < PearDragonLogic.PARKING_RADIUS + 6, "Drache fliegt davon: " + strayed);

            // 7. Schere nimmt den Sattel ab
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d]}");
            game.getServer().runCommand("tp " + DRAGON + " 3 " + Y + " 0.5");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 20");
            hold(context, game, "shears");
            use(context);
            check(!read(game, PearDragonRideClientGameTest::saddled), "Schere nimmt den Sattel nicht ab");
        }
    }

    private static void hold(ClientGameTestContext context, TestSingleplayerContext game, String item) {
        String id = item.contains(":") ? item : "minecraft:" + item;
        game.getServer().runCommand("item replace entity @p weapon.mainhand with " + id);
        context.waitTicks(5);
    }

    private static void use(ClientGameTestContext context) {
        context.getInput().pressKey(o -> o.keyUse);
        context.waitTicks(6);
    }

    private static void look(ClientGameTestContext context, float pitch) {
        context.runOnClient(client -> {
            client.player.setYRot(-90);
            client.player.setXRot(pitch);
        });
    }

    @FunctionalInterface
    private interface Reader<T> {
        T read(MinecraftServer server);
    }

    private static <T> T read(TestSingleplayerContext game, Reader<T> reader) {
        return game.getServer().computeOnServer(reader::read);
    }

    private static void setOwner(TestSingleplayerContext game, UUID owner) {
        String ints = Arrays.stream(UUIDUtil.uuidToIntArray(owner))
                .mapToObj(Integer::toString)
                .collect(Collectors.joining(","));
        game.getServer().runCommand("data merge entity " + DRAGON + " {Owner:[I;" + ints + "]}");
    }

    private static UUID playerId(TestSingleplayerContext game) {
        return read(game, server -> player(server).getUUID());
    }

    private static boolean ownedByPlayer(MinecraftServer server) {
        EntityReference<LivingEntity> owner = dragon(server).getOwnerReference();
        return owner != null && owner.matches(player(server));
    }

    private static boolean saddled(MinecraftServer server) {
        return dragon(server).isSaddled();
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static PearDragon dragon(MinecraftServer server) {
        return server.overworld()
                .getEntitiesOfClass(PearDragon.class, new AABB(-100, Y - 60, -100, 150, Y + 100, 100))
                .getFirst();
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
