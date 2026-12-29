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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

// Beschützer-Verhalten: Zombie-Nahkampf (inkl. Besiegen), Skelett-Pfeil, Gegenproben (kein Besitzer, fremder
// Besitzer, Wolf), Besänftigen mit Birne, Werte & Migration (0/64 Birnen, 0.13.20-NBT), Besitzer-Schutz (nie
// zurückbeißen, laufender Kampf bleibt, Sweep verschont ihn, fremder Besitzer beißt zurück).
// Screenshot pear_dragon_guard unter build/run/clientGameTest/screenshots.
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

            // a) + e) + g) Zombie trifft den Besitzer -> Drache greift an, verletzt und besiegt den Zombie + Bild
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
            waitUntil(
                    context,
                    game,
                    "Ausgewachsener Drache besiegt den Zombie nicht",
                    server -> findFirst(server, Zombie.class) == null);
            cleanupMobs(game);
            resetPlayer(game);

            // b) Skelett trifft den Besitzer mit Pfeil -> Drache greift den Schützen an
            game.getServer().runCommand("tp " + DRAGON + " -2.5 " + Y + " -2.5");
            game.getServer().runCommand("summon minecraft:skeleton 5.5 " + Y + " 0.5");
            equipSunProtection(game, Skeleton.class);
            game.getServer().runOnServer(server -> {
                Skeleton skeleton = findFirst(server, Skeleton.class);
                if (skeleton != null) {
                    skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
                    skeleton.setTarget(player(server));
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
            discardDragons(game);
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
            cleanupMobs(game);
            resetPlayer(game);

            // f) Werte bei 0 und 64 Birnen, 60 Leben nach Speichern/Laden, Migration alter 0.13.20-Basiswerte (16/3)
            discardDragons(game);
            game.getServer().runCommand("summon mc3ver:pear_dragon 3.0 " + Y + " 0.5 {NoAI:1b}");
            checkStats(game, "Klein (0 Birnen)", PearDragonLogic.BABY_MAX_HEALTH, PearDragonLogic.BABY_ATTACK_DAMAGE);
            check(
                    Math.abs(read(game, server -> dragon(server).getHealth()) - PearDragonLogic.BABY_MAX_HEALTH) < 0.01,
                    "Kleiner Drache startet nicht mit vollen 24 Leben");

            // Migration klein: alte Basiswerte 16/3 im NBT -> neue 24/5, aktuelle 16 Leben bleiben
            game.getServer()
                    .runCommand("data merge entity " + DRAGON
                            + " {Health:16.0f,attributes:[{id:\"minecraft:max_health\",base:16.0d},"
                            + "{id:\"minecraft:attack_damage\",base:3.0d}]}");
            checkStats(
                    game,
                    "Migration klein (0.13.20)",
                    PearDragonLogic.BABY_MAX_HEALTH,
                    PearDragonLogic.BABY_ATTACK_DAMAGE);
            check(
                    Math.abs(read(game, server -> dragon(server).getHealth()) - 16.0f) < 0.01,
                    "Migration klein hat aktuelle Leben verändert");

            // Migration ausgewachsen: alte Basiswerte 16/3 im NBT + 64 Birnen -> 60/10, aktuelle 16 Leben bleiben
            game.getServer()
                    .runCommand("data merge entity " + DRAGON
                            + " {PearsEaten:" + PearDragonLogic.PEARS_TO_GROW
                            + ",Health:16.0f,attributes:[{id:\"minecraft:max_health\",base:16.0d},"
                            + "{id:\"minecraft:attack_damage\",base:3.0d}]}");
            checkStats(
                    game,
                    "Migration ausgewachsen (0.13.20)",
                    PearDragonLogic.GROWN_MAX_HEALTH,
                    PearDragonLogic.GROWN_ATTACK_DAMAGE);
            check(
                    Math.abs(read(game, server -> dragon(server).getHealth()) - 16.0f) < 0.01,
                    "Migration ausgewachsen hat aktuelle Leben verändert");

            // Ausgewachsen mit 60 Leben: nach Speichern und Laden (data merge entity) weiterhin 60
            game.getServer().runCommand("data merge entity " + DRAGON + " {Health:60.0f}");
            game.getServer().runCommand("data merge entity " + DRAGON + " {OnGround:1b}");
            check(
                    Math.abs(read(game, server -> dragon(server).getHealth()) - PearDragonLogic.GROWN_MAX_HEALTH)
                            < 0.01,
                    "60 Leben wurden beim Speichern und Laden gekappt");
            checkStats(
                    game,
                    "Ausgewachsen (64 Birnen)",
                    PearDragonLogic.GROWN_MAX_HEALTH,
                    PearDragonLogic.GROWN_ATTACK_DAMAGE);

            // h) Besitzer schlägt den Drachen: Leben sinkt, kein Ziel, Besitzer verliert über >= 100 Ticks kein Leben
            setOwner(game, ownerId);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d]}");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 25");
            game.getServer().runCommand("tp " + DRAGON + " 3.0 " + Y + " 0.5");
            game.getServer().runCommand("item replace entity @p weapon.mainhand with air");
            context.waitTicks(20);
            float healthBeforeOwnerHit = read(game, server -> dragon(server).getHealth());
            float playerHealthBefore = read(game, server -> player(server).getHealth());
            context.getInput().pressKey(o -> o.keyAttack);
            context.waitTicks(2);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            check(
                    read(game, server -> dragon(server).getHealth() < healthBeforeOwnerHit),
                    "Direkter Schlag des Besitzers verletzt den Drachen nicht");
            // Auch direkter setTarget-Versuch darf den Besitzer nicht als Ziel setzen
            game.getServer().runOnServer(server -> dragon(server).setTarget(player(server)));
            check(read(game, server -> dragon(server).getTarget() == null), "Drache nimmt Besitzer als Ziel");
            context.waitTicks(100);
            check(
                    read(game, server -> dragon(server).getTarget() == null),
                    "Drache hat Besitzer innerhalb von 100 Ticks als Ziel gewählt");
            check(
                    read(game, server -> player(server).getHealth() >= playerHealthBefore),
                    "Besitzer hat nach Schlag auf eigenen Drachen Leben verloren");
            resetPlayer(game);

            // i) Besitzer schlägt Drachen während des Kampfs gegen ein Monster: Ziel bleibt das Monster
            game.getServer().runCommand("summon minecraft:zombie 7.5 " + Y + " 0.5 {NoAI:1b}");
            equipSunProtection(game, Zombie.class);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d]}");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 25");
            game.getServer().runCommand("tp " + DRAGON + " 3.0 " + Y + " 0.5");
            game.getServer().runOnServer(server -> dragon(server).setTarget(findFirst(server, Zombie.class)));
            context.waitTicks(20);
            float healthBeforeMidFightHit = read(game, server -> dragon(server).getHealth());
            context.getInput().pressKey(o -> o.keyAttack);
            context.waitTicks(2);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            context.waitTicks(20);
            check(
                    read(game, server -> dragon(server).getHealth() < healthBeforeMidFightHit),
                    "Schlag im Kampf verletzt den Drachen nicht");
            check(
                    read(game, server -> dragon(server).getTarget() instanceof Zombie),
                    "Drache hat nach Treffer durch Besitzer das Monster als Ziel verloren");
            cleanupMobs(game);
            resetPlayer(game);

            // j) Rundumschlag (Sweep) auf Monster neben dem Drachen: beide Monster verletzt, Drache unversehrt
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d],Health:60.0f}");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 10");
            game.getServer().runCommand("tp " + DRAGON + " 2.5 " + Y + " -0.8");
            game.getServer().runCommand("summon minecraft:zombie 2.5 " + Y + " 0.5 {NoAI:1b}");
            game.getServer().runCommand("summon minecraft:zombie 2.5 " + Y + " 1.4 {NoAI:1b}");
            game.getServer().runOnServer(server -> {
                for (Zombie z : server.overworld()
                        .getEntitiesOfClass(Zombie.class, new AABB(-40, Y - 40, -40, 40, Y + 40, 40))) {
                    z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
                }
            });
            game.getServer().runCommand("item replace entity @p weapon.mainhand with minecraft:iron_sword");
            context.waitTicks(25);
            float healthBeforeSweep = read(game, server -> dragon(server).getHealth());
            context.getInput().pressKey(o -> o.keyAttack);
            context.waitTicks(5);
            int hurtZombies = read(game, server -> (int)
                    server
                            .overworld()
                            .getEntitiesOfClass(Zombie.class, new AABB(-40, Y - 40, -40, 40, Y + 40, 40))
                            .stream()
                            .filter(z -> z.getHealth() < z.getMaxHealth())
                            .count());
            check(hurtZombies == 2, "Rundumschlag hat nicht beide Zombies getroffen (" + hurtZombies + "/2)");
            check(
                    read(game, server -> dragon(server).getHealth() == healthBeforeSweep),
                    "Rundumschlag des Besitzers hat den eigenen Drachen verletzt");
            cleanupMobs(game);
            resetPlayer(game);

            // k) Gegenprobe: Bei fremdem Besitzer nimmt der Drache den schlagenden Spieler als Ziel
            setOwner(game, STRANGER);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:1b,Motion:[0d,0d,0d]}");
            game.getServer().runCommand("tp @p 0.5 " + Y + " 0.5 -90 25");
            game.getServer().runCommand("tp " + DRAGON + " 3.0 " + Y + " 0.5");
            game.getServer().runCommand("item replace entity @p weapon.mainhand with air");
            context.waitTicks(20);
            context.getInput().pressKey(o -> o.keyAttack);
            context.waitTicks(2);
            game.getServer().runCommand("data merge entity " + DRAGON + " {NoAI:0b}");
            waitUntil(
                    context,
                    game,
                    "Fremder Drache nimmt schlagenden Spieler nicht als Ziel",
                    server -> dragon(server).getTarget() == player(server));
        }
    }

    private static void checkStats(
            TestSingleplayerContext game, String label, double expectedHealth, double expectedDamage) {
        double maxHealth = read(game, server -> dragon(server).getAttributeBaseValue(Attributes.MAX_HEALTH));
        double attackDamage = read(game, server -> dragon(server).getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
        check(
                Math.abs(maxHealth - expectedHealth) < 0.01,
                label + ": MAX_HEALTH " + maxHealth + " statt " + expectedHealth);
        check(
                Math.abs(attackDamage - expectedDamage) < 0.01,
                label + ": ATTACK_DAMAGE " + attackDamage + " statt " + expectedDamage);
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

    private static void discardDragons(TestSingleplayerContext game) {
        game.getServer().runOnServer(server -> {
            for (PearDragon d : server.overworld()
                    .getEntitiesOfClass(PearDragon.class, new AABB(-40, Y - 40, -40, 40, Y + 40, 40))) {
                d.discard();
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
