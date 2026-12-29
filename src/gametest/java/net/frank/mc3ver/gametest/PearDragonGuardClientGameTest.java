package net.frank.mc3ver.gametest;

import java.util.Arrays;
import java.util.List;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

// Beschützer-Verhalten: Zombie-Nahkampf, Skelett-Pfeil, Gegenproben (kein Besitzer, fremder Besitzer, Wolf),
// Besänftigen mit Birne. Screenshot pear_dragon_guard unter build/run/clientGameTest/screenshots.
public class PearDragonGuardClientGameTest implements FabricClientGameTest {

    private static final int Y = 150;
    private static final UUID STRANGER = new UUID(1, 2);
    private static final String DRAGON = "@e[type=mc3ver:pear_dragon,limit=1]";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runCommand("gamerule advance_time false");
            game.getServer().runCommand("gamerule advance_weather false");
            game.getServer().runCommand("gamerule spawn_mobs false");
            game.getServer().runCommand("time set 6000");
            game.getServer().runCommand("weather clear");
            game.getServer().runCommand("difficulty easy");
            game.getServer().runCommand("fill -20 " + (Y - 1) + " -20 20 " + (Y - 1) + " 20 stone");
            game.getServer().runCommand("fill -20 " + Y + " -20 20 " + (Y + 12) + " 20 air");
            game.getServer().runCommand("gamemode survival @p");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 12");
            game.getConnection().waitForChunksRender();
            context.waitTicks(20);

            context.runOnClient(client -> {
                if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
            });

            UUID ownerId = read(game, server -> player(server).getUUID());

            // a) + e) Zombie trifft den Besitzer -> Drache greift an, Zombie verliert Leben durch den Drachen + Bild
            summonDragon(game, 3.0, Y, -2.5, ownerId);
            game.getServer().runCommand("summon minecraft:zombie 3.5 " + Y + " 0.5");
            equipSunProtection(game, Zombie.class);
            context.runOnClient(client -> {
                client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                client.options.fov().set(60);
            });
            waitUntil(
                    context,
                    game,
                    "Zombie trifft Besitzer nicht",
                    server -> player(server).getLastHurtByMob() instanceof Zombie);
            waitUntil(
                    context,
                    game,
                    "Drache nimmt Zombie nicht als Ziel",
                    server -> dragon(server).getTarget() instanceof Zombie);
            waitUntil(context, game, "Drache verletzt den Zombie nicht", server -> {
                Zombie zombie = findFirst(server, Zombie.class);
                PearDragon dragon = dragon(server);
                return zombie != null && hurtByDragon(zombie, dragon);
            });
            context.takeScreenshot("pear_dragon_guard");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            cleanupMobs(game);
            resetPlayer(game);

            // b) Skelett trifft den Besitzer mit Pfeil -> Drache greift den Schützen an
            game.getServer().runCommand("tp " + DRAGON + " 2.5 " + Y + " -2.5");
            game.getServer().runCommand("summon minecraft:skeleton 8.5 " + Y + " 0.5");
            equipSunProtection(game, Skeleton.class);
            game.getServer().runOnServer(server -> {
                Skeleton skeleton = findFirst(server, Skeleton.class);
                if (skeleton != null) {
                    skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
                }
            });
            waitUntil(
                    context,
                    game,
                    "Skelett trifft Besitzer nicht",
                    server -> player(server).getLastHurtByMob() instanceof Skeleton);
            waitUntil(
                    context,
                    game,
                    "Drache nimmt Skelett nicht als Ziel",
                    server -> dragon(server).getTarget() instanceof Skeleton);
            waitUntil(context, game, "Drache verletzt das Skelett nicht", server -> {
                Skeleton skeleton = findFirst(server, Skeleton.class);
                PearDragon dragon = dragon(server);
                return skeleton != null && hurtByDragon(skeleton, dragon);
            });
            cleanupMobs(game);
            resetPlayer(game);

            // c1) Gegenprobe: Drache ohne Besitzer reagiert nicht
            game.getServer().runCommand("kill @e[type=mc3ver:pear_dragon]");
            summonDragon(game, 3.0, Y, -2.5, null);
            int beforeUnowned = read(game, server -> player(server).getLastHurtByMobTimestamp());
            game.getServer().runCommand("summon minecraft:zombie 2.5 " + Y + " 0.5");
            equipSunProtection(game, Zombie.class);
            waitUntil(
                    context,
                    game,
                    "Zombie trifft Spieler nicht (ohne Besitzer)",
                    server -> player(server).getLastHurtByMob() instanceof Zombie
                            && player(server).getLastHurtByMobTimestamp() != beforeUnowned);
            game.getServer().runCommand("data merge entity @e[type=minecraft:zombie,limit=1] {NoAI:1b}");
            context.waitTicks(35);
            check(read(game, server -> dragon(server).getTarget() == null), "Drache ohne Besitzer hat Ziel gewählt");
            cleanupMobs(game);
            resetPlayer(game);

            // c2) Gegenprobe: Drache mit fremdem Besitzer reagiert nicht
            setOwner(game, STRANGER);
            int beforeForeign = read(game, server -> player(server).getLastHurtByMobTimestamp());
            game.getServer().runCommand("summon minecraft:zombie 2.5 " + Y + " 0.5");
            equipSunProtection(game, Zombie.class);
            waitUntil(
                    context,
                    game,
                    "Zombie trifft Spieler nicht (fremder Besitzer)",
                    server -> player(server).getLastHurtByMob() instanceof Zombie
                            && player(server).getLastHurtByMobTimestamp() != beforeForeign);
            game.getServer().runCommand("data merge entity @e[type=minecraft:zombie,limit=1] {NoAI:1b}");
            context.waitTicks(35);
            check(read(game, server -> dragon(server).getTarget() == null), "Fremder Drache hat Ziel gewählt");
            cleanupMobs(game);
            resetPlayer(game);

            // c3) Gegenprobe: Angreifer ist kein Monster (Wolf) -> kein Ziel
            setOwner(game, ownerId);
            int beforeWolf = read(game, server -> player(server).getLastHurtByMobTimestamp());
            game.getServer().runCommand("summon minecraft:wolf 2.5 " + Y + " 0.5");
            game.getServer().runOnServer(server -> {
                Wolf wolf = findFirst(server, Wolf.class);
                if (wolf != null) {
                    wolf.setTarget(player(server));
                }
            });
            waitUntil(
                    context,
                    game,
                    "Wolf trifft Besitzer nicht",
                    server -> player(server).getLastHurtByMob() instanceof Wolf
                            && player(server).getLastHurtByMobTimestamp() != beforeWolf);
            game.getServer().runCommand("data merge entity @e[type=minecraft:wolf,limit=1] {NoAI:1b}");
            context.waitTicks(35);
            check(read(game, server -> dragon(server).getTarget() == null), "Drache greift Nicht-Monster (Wolf) an");
            cleanupMobs(game);
            resetPlayer(game);

            // d) Birne während des Kampfs besänftigt ihn, er greift wegen des alten Treffers nicht erneut an
            int beforeCalm = read(game, server -> player(server).getLastHurtByMobTimestamp());
            game.getServer().runCommand("summon minecraft:zombie 2.5 " + Y + " 0.5");
            equipSunProtection(game, Zombie.class);
            waitUntil(
                    context,
                    game,
                    "Zombie trifft Besitzer nicht (Besänftigen)",
                    server -> player(server).getLastHurtByMob() instanceof Zombie
                            && player(server).getLastHurtByMobTimestamp() != beforeCalm);
            waitUntil(
                    context,
                    game,
                    "Drache greift Zombie vor Besänftigen nicht an",
                    server -> dragon(server).getTarget() instanceof Zombie);
            // Zombie stillstellen und wegschieben, damit kein neuer Treffer entsteht
            game.getServer().runCommand("data merge entity @e[type=minecraft:zombie,limit=1] {NoAI:1b}");
            game.getServer().runCommand("tp @e[type=minecraft:zombie,limit=1] 6.5 " + Y + " 0.5");
            // Drache vor den Spieler halten und per Birne besänftigen
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d]}");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 25");
            game.getServer().runCommand("tp " + DRAGON + " 3.0 " + Y + " 0.5");
            game.getServer().runCommand("item replace entity @p weapon.mainhand with mc3ver:pear 4");
            context.waitTicks(10);
            context.getInput().pressKey(o -> o.keyUse);
            context.waitTicks(5);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            context.waitTicks(40);
            check(
                    read(game, server -> dragon(server).getTarget() == null),
                    "Drache greift nach Birne wegen des alten Treffers erneut an");
        }
    }

    private static boolean hurtByDragon(LivingEntity victim, PearDragon dragon) {
        if (victim.getHealth() >= victim.getMaxHealth()) {
            return false;
        }
        DamageSource source = victim.getLastDamageSource();
        return source != null && source.getEntity() == dragon;
    }

    private static void summonDragon(TestSingleplayerContext game, double x, double y, double z, UUID owner) {
        String ownerNbt = owner == null ? "" : ",Owner:[I;" + uuidInts(owner) + "]";
        game.getServer()
                .runCommand("summon mc3ver:pear_dragon " + x + " " + y + " " + z + " {PearsEaten:"
                        + PearDragonLogic.PEARS_TO_GROW + ownerNbt + "}");
    }

    private static void setOwner(TestSingleplayerContext game, UUID owner) {
        game.getServer().runCommand("data merge entity " + DRAGON + " {Owner:[I;" + uuidInts(owner) + "]}");
    }

    private static String uuidInts(UUID uuid) {
        return Arrays.stream(UUIDUtil.uuidToIntArray(uuid))
                .mapToObj(Integer::toString)
                .collect(Collectors.joining(","));
    }

    private static <T extends LivingEntity> void equipSunProtection(TestSingleplayerContext game, Class<T> type) {
        game.getServer().runOnServer(server -> {
            T mob = findFirst(server, type);
            if (mob != null) {
                mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            }
        });
    }

    private static void cleanupMobs(TestSingleplayerContext game) {
        game.getServer().runCommand("kill @e[type=minecraft:zombie]");
        game.getServer().runCommand("kill @e[type=minecraft:skeleton]");
        game.getServer().runCommand("kill @e[type=minecraft:wolf]");
        game.getServer().runCommand("kill @e[type=minecraft:arrow]");
    }

    private static void resetPlayer(TestSingleplayerContext game) {
        game.getServer().runOnServer(server -> {
            ServerPlayer p = player(server);
            p.setHealth(p.getMaxHealth());
            p.setLastHurtByMob(null);
        });
        game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 12");
    }

    @FunctionalInterface
    private interface Reader<T> {
        T read(MinecraftServer server);
    }

    private static <T> T read(TestSingleplayerContext game, Reader<T> reader) {
        return game.getServer().computeOnServer(reader::read);
    }

    @FunctionalInterface
    private interface Condition {
        boolean test(MinecraftServer server);
    }

    private static void waitUntil(
            ClientGameTestContext context, TestSingleplayerContext game, String failure, Condition condition) {
        for (int i = 0; i < 60; i++) {
            context.waitTicks(5);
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

    private static <T extends LivingEntity> T findFirst(MinecraftServer server, Class<T> type) {
        List<T> mobs = server.overworld().getEntitiesOfClass(type, new AABB(-40, Y - 40, -40, 40, Y + 40, 40));
        return mobs.isEmpty() ? null : mobs.getFirst();
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
