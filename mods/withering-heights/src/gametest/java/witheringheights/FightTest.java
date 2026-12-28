package witheringheights;

import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import photo.Photo;

/** A whole fight: attacks, second phase, death and the star, then the weapon. */
public class FightTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            var server = game.getServer();
            for (String c : new String[] {"difficulty hard", "gamemode creative @p", "time set noon", "tp @p 0 -60 -9 0 -10", "summon wither 0 -59 0"}) server.runCommand(c);
            context.getInput().resizeWindow(1600, 900);
            context.waitTicks(60);
            float health = server.computeOnServer(s -> wither(s.overworld()).getMaxHealth());
            check(health == 600, "the wither must have 600 health, has " + health);

            Set<String> attacks = new TreeSet<>();
            for (int t = 0; t < 3000 && attacks.size() < 3; t++) {
                context.waitTick();
                Set<String> now = server.computeOnServer(s -> tags(s.overworld(), "wither_rework.boss.wither.attack."));
                if (attacks.addAll(now)) picture(context, server, "photo-attack-" + String.join("", now));
                if (t % 100 == 0) server.runCommand("execute at @e[type=wither,limit=1] run tp @p ~ -60 ~-7 facing entity @e[type=wither,limit=1]");
            }
            System.out.println("FIGHT attacks in phase 1: " + attacks);
            check(attacks.size() >= 3, "three attacks expected in the first phase: " + attacks);
            context.takeScreenshot("photo-fight");

            server.runCommand("data modify entity @e[type=wither,limit=1] Health set value 280f");
            int phase = until(context, 1200, () -> server.computeOnServer(s -> score(s.overworld(), "wither.phase") >= 2));
            System.out.println("FIGHT second phase after " + phase + " ticks");
            Set<String> later = new TreeSet<>();
            for (int t = 0; t < 4000 && !later.contains("5"); t++) {
                context.waitTick();
                Set<String> now = server.computeOnServer(s -> tags(s.overworld(), "wither_rework.boss.wither.attack."));
                if (later.addAll(now) && !attacks.containsAll(now)) picture(context, server, "photo-attack-" + String.join("", now));
                if (t % 100 == 0) server.runCommand("execute at @e[type=wither,limit=1] run tp @p ~ -60 ~-7 facing entity @e[type=wither,limit=1]");
            }
            System.out.println("FIGHT attacks in phase 2: " + later);
            context.takeScreenshot("photo-phase2");

            server.runCommand("data merge entity @e[type=wither,limit=1] {Invulnerable:0b}");
            until(context, 1200, () -> {
                server.runCommand("damage @e[type=wither,limit=1] 5000 minecraft:player_attack by @p");
                return server.computeOnServer(s -> wither(s.overworld()) == null || wither(s.overworld()).entityTags().contains("wither_rework.boss.wither.death_anim"));
            });
            context.waitTicks(60);
            context.takeScreenshot("photo-death");
            check(server.computeOnServer(s -> wither(s.overworld()) != null), "the death animation must play before the wither is gone");
            int star = until(context, 600, () -> server.computeOnServer(s -> {
                for (Entity e : s.overworld().getAllEntities()) if (e instanceof ItemEntity i && i.getItem().is(Items.NETHER_STAR)) return true;
                return false;
            }));
            System.out.println("FIGHT nether star after " + star + " ticks");

            // the wither leaves craters, so the target gets fresh ground
            for (String c : new String[] {"kill @e[type=!player]", "fill -8 -63 -4 8 -61 12 dirt", "fill -8 -60 -4 8 -50 12 air", "clear @p", "gamemode survival @p", "tp @p 0 -60 0 0 0", "effect give @p resistance 60 4 true", "function wither_rework:give/soul_rocker", "summon husk 0 -60 6 {NoAI:1b}"}) server.runCommand("execute as @p at @s run " + c);
            context.waitTicks(20);
            context.takeScreenshot("photo-weapon");
            context.getInput().holdKey(o -> o.keyUse);
            float before = server.computeOnServer(s -> husk(s.overworld()));
            int hit = until(context, 200, () -> server.computeOnServer(s -> husk(s.overworld()) < before));
            context.getInput().releaseKey(o -> o.keyUse);
            System.out.println("FIGHT the Soul String hurt a husk after " + hit + " ticks");
        }
    }

    /** A few pictures while an attack runs, from further back, without the interface. */
    static void picture(ClientGameTestContext context, net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String name) {
        if (!Photo.wanted()) return;
        context.getInput().pressKey(o -> o.keyToggleGui);
        server.runCommand("gamemode spectator @p");
        for (int i = 0; i < 4; i++) {
            context.waitTicks(12);
            server.runCommand("execute as @p at @e[type=wither,limit=1] rotated ~ 0 positioned ^ ^1 ^13 facing entity @e[type=wither,limit=1] eyes run tp @s ~ ~ ~ ~ ~");
            context.waitTicks(3);
            context.takeScreenshot(name + "-" + i);
        }
        server.runCommand("gamemode creative @p");
        context.getInput().pressKey(o -> o.keyToggleGui);
    }

    interface Wait { boolean done(); }

    static int until(ClientGameTestContext context, int most, Wait wait) {
        for (int t = 0; t < most; t++) {
            if (wait.done()) return t;
            context.waitTick();
        }
        throw new AssertionError("nothing happened within " + most + " ticks");
    }

    static WitherBoss wither(ServerLevel level) {
        for (Entity e : level.getAllEntities()) if (e instanceof WitherBoss w) return w;
        return null;
    }

    static float husk(ServerLevel level) {
        for (Entity e : level.getAllEntities()) if (e.getType() == EntityTypes.HUSK) return ((net.minecraft.world.entity.LivingEntity) e).getHealth();
        return 0;
    }

    static Set<String> tags(ServerLevel level, String start) {
        Set<String> found = new TreeSet<>();
        WitherBoss w = wither(level);
        if (w != null) for (String t : w.entityTags()) if (t.startsWith(start) && t.length() == start.length() + 1) found.add(t.substring(start.length()));
        return found;
    }

    static int score(ServerLevel level, String objective) {
        var board = level.getScoreboard();
        var info = board.getPlayerScoreInfo(wither(level), board.getObjective(objective));
        return info == null ? 0 : info.value();
    }

    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
}
