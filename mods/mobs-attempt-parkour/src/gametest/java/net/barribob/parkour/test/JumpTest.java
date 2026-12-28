package net.barribob.parkour.test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.barribob.parkour.Parkour;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.entity.EntityTypeTest;
import photo.Photo;

/** Puts mobs on narrow bridges with a hole in the middle and a villager or player at the far end, and sees who gets across. */
public class JumpTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            run(game, "difficulty normal", "time set midnight", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode spectator @p", "tp @p 10 -30 -14 0 40");
            Map<String, Integer> usual = Parkour.mobs;
            check(usual.size() == 16 && usual.get("minecraft:zombie") == 1, "the usual mobs: " + usual);

            String zombie = "zombie", baby = "zombie", creeper = "creeper";
            Parkour.mobs = Map.of();
            check(!crosses(context, game, zombie, ",IsBaby:0b", "air", 1, "villager"), "a zombie without the mod must stay on its side");
            Parkour.mobs = usual;
            check(crosses(context, game, zombie, ",IsBaby:0b", "air", 1, "villager"), "a zombie must jump a gap of one block");
            check(crosses(context, game, zombie, ",IsBaby:0b", "lava", 1, "villager"), "a zombie must jump over lava");
            check(crosses(context, game, baby, ",IsBaby:1b", "air", 2, "villager"), "a small zombie must jump a gap of two blocks");
            check(crosses(context, game, "vindicator", "", "air", 1, "villager"), "a vindicator must jump a gap");
            check(crosses(context, game, "iron_golem", "", "air", 1, "zombie"), "an iron golem must jump a gap");
            check(!crosses(context, game, zombie, ",IsBaby:0b", "air", 7, "villager"), "seven blocks are too far");

            Path file = context.computeOnClient(mc -> mc.gameDirectory.toPath().resolve("config/mobs_attempt_parkour/config.json"));
            try {
                check(Files.readString(file).contains("\"mobId\": \"minecraft:zombie\""), "the settings file must be there");
                Files.writeString(file, "{\"data\":[{\"priority\":1,\"mobId\":\"minecraft:pillager\"}],\"configVersion\":\"0.2.1\"}");
                check(Parkour.load(file).equals(Map.of("minecraft:pillager", 1)), "only the mobs in the settings may jump");
                Files.writeString(file, "nonsense");
                check(Parkour.load(file).equals(usual), "a broken settings file must not stop the game");
            } catch (java.io.IOException e) { throw new AssertionError(e); }
        }
        if (Photo.wanted()) try (Photo photo = new Photo(context, "5")) { photos(photo); }
    }

    /** Whether the mob reaches the far side within 15 seconds. */
    static boolean crosses(ClientGameTestContext context, TestSingleplayerContext game, String mob, String more, String hole, int width, String bait) {
        run(game, "fill -3 -45 -10 3 -30 20 air", "kill @e[type=!player]", "fill 0 -41 -8 0 -40 -1 stone", "fill 0 -41 " + width + " 0 -40 " + (width + 7) + " stone",
                "fill -1 -39 -9 -1 -38 " + (width + 8) + " barrier", "fill 1 -39 -9 1 -38 " + (width + 8) + " barrier");
        if (!hole.equals("air")) run(game, "fill 0 -41 0 0 -41 " + (width - 1) + " stone", "fill -1 -40 0 -1 -40 " + (width - 1) + " stone", "fill 1 -40 0 1 -40 " + (width - 1) + " stone", "fill 0 -40 0 0 -40 " + (width - 1) + " " + hole);
        run(game, "summon " + bait + " 0.5 -39 " + (width + 6.5) + " {NoAI:1b,Invulnerable:1b,Tags:[\"bait\"]}", "summon " + mob + " 0.5 -39 -6.5 {Tags:[\"jumper\"],PersistenceRequired:1b" + more + "}");
        String end = "nowhere";
        for (int t = 0; t < 300; t += 5) {
            context.waitTicks(5);
            double[] at = game.getServer().computeOnServer(s -> {
                List<? extends Mob> all = s.overworld().getEntities(EntityTypeTest.forClass(Mob.class), e -> e.entityTags().contains("jumper"));
                return all.isEmpty() ? null : new double[] {all.getFirst().getY(), all.getFirst().getZ()};
            });
            if (at == null) break;
            end = at[0] + " " + at[1];
            if (at[0] > -39.1 && at[1] > width + 0.3) {
                System.out.println("JUMP " + mob + more + " got over " + width + " of " + hole + " after " + t + " ticks");
                return true;
            }
        }
        System.out.println("JUMP " + mob + more + " did not get over " + width + " of " + hole + ", it ended at " + end);
        return false;
    }

    static void photos(Photo photo) {
        var ground = photo.ground(0, 0);
        int y = ground.getY() + 24;
        String[] parts = {"-3 %d -14 3 %d -2 stone_bricks", "-3 %d 0 3 %d 5 stone_bricks", "-3 %d 7 3 %d 20 stone_bricks", "-3 %d -14 -3 %d -2 stone_brick_wall", "3 %d -14 3 %d -2 stone_brick_wall", "-3 %d 0 -3 %d 5 stone_brick_wall", "3 %d 0 3 %d 5 stone_brick_wall", "-3 %d 7 -3 %d 20 stone_brick_wall", "3 %d 7 3 %d 20 stone_brick_wall"};
        for (int i = 0; i < parts.length; i++) photo.run("fill " + String.format(parts[i], i < 3 ? y - 1 : y, y));
        photo.run("fill -2 " + y + " -14 2 " + y + " 20 air", "fill -3 " + y + " -14 -3 " + y + " 20 air", "fill 3 " + y + " -14 3 " + y + " 20 air");
        double[][] from = {{8, y + 1.5, -1, 0, y + 0.6, -0.6}, {-7, y + 2.2, 1, 0, y + 0.6, -1}, {2.6, y + 2, 4, -0.5, y + 0.6, -1.5}};
        for (int view = 0; view < from.length; view++) {
            photo.run("kill @e[type=!player]", "summon villager 0.5 " + y + " 18 {NoAI:1b,Invulnerable:1b}");
            double[] f = from[view];
            photo.from(f[0], f[1], f[2], f[3], f[4], f[5]);
            photo.context.waitTicks(20);
            String hat = "PersistenceRequired:1b,equipment:{head:{id:\"leather_helmet\",count:1}}";
            photo.run("summon zombie -1.5 " + y + " -6 {" + hat + ",IsBaby:0b}", "summon zombie 0.5 " + y + " -7.5 {" + hat + ",IsBaby:0b}", "summon zombie 2 " + y + " -6.5 {" + hat + ",IsBaby:0b}", "summon vindicator 1 " + y + " -9 {PersistenceRequired:1b}", "summon zombie -0.5 " + y + " -10 {" + hat + ",IsBaby:1b}", "summon zombie_villager -2 " + y + " -9 {" + hat + ",IsBaby:0b}");
            for (int i = 0; i < 26; i++) { photo.context.waitTicks(4); photo.take("photo-jump-" + view + "-" + (char) ('a' + i)); }
        }
    }

    static void run(TestSingleplayerContext game, String... commands) { for (String c : commands) game.getServer().runCommand(c); }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
