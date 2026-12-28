package me.ichun.mods.dogslie.test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import me.ichun.mods.dogslie.LetSleepingDogsLie;
import me.ichun.mods.dogslie.Nap;
import me.ichun.mods.dogslie.Pose;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.animal.wolf.Wolf;
import photo.Photo;

/** Lets a dog lie down, wakes it by walking up to it, and lines up every pose for a look. */
public class NapTest implements FabricClientGameTest {
    static final String[] FRONT = {"Straight", "Sprawled", "SprawledBack", "SkewedL", "SkewedR", "SideL", "SideR"}, BACK = {"Straight", "StraightBack", "Sprawled", "SprawledBack", "Straight", "SideL", "SideR"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "tp @p 0 -60 -8 0 0", "summon wolf 0 -60 0 {NoAI:1b}", "data modify entity @e[type=wolf,limit=1] Owner set from entity @p UUID"}) game.getServer().runCommand(c);
            context.waitFor(mc -> !dogs(mc).isEmpty());
            context.waitTicks(20);
            game.getServer().runCommand("data modify entity @e[type=wolf,limit=1] Sitting set value 1b");
            context.waitTicks(200);
            check(pose(context) == null, "a dog must sit for a while first");
            int slept = context.waitFor(mc -> nap(dogs(mc).getFirst()).pose != null, 200);
            System.out.println("DOG lay down after about " + (200 + slept) + " ticks: " + pose(context));
            game.getServer().runCommand("tp @p 0 -60 -2 0 30");
            context.waitFor(mc -> nap(dogs(mc).getFirst()).pose == null, 40);
            System.out.println("DOG got up for its owner");
            game.getServer().runCommand("tp @p 0 -60 -8 0 0");
            context.waitFor(mc -> nap(dogs(mc).getFirst()).pose != null, 400);
            context.runOnClient(mc -> LetSleepingDogsLie.config.getsUpFor = me.ichun.mods.dogslie.ModConfig.GetsUpFor.NOBODY);
            game.getServer().runCommand("tp @p 0 -60 -2 0 30");
            context.waitTicks(40);
            check(pose(context) != null, "it must stay down when set to get up for nobody");
            game.getServer().runCommand("kill @e[type=wolf]");
            context.waitTicks(30);

            // every pose, on dogs and puppies that were sitting before they came into view
            String[] coats = {"pale", "woods", "ashen", "black", "chestnut", "rusty", "spotted"};
            for (int i = 0; i < 14; i++)
                game.getServer().runCommand("summon wolf " + (7.5 - i % 7 * 2.5) + " -60 " + (i < 7 ? 3 : 0) + " {NoAI:1b,Sitting:1b,CollarColor:" + (i * 2 + 1) % 16 + "b,Rotation:[" + (i % 2 == 0 ? 150 : 215) + "f,0f],variant:\"" + coats[i % 7] + "\"" + (i < 7 ? "" : ",Age:-24000") + (i % 7 == 2 && i < 7 ? ",equipment:{body:{id:\"wolf_armor\",count:1}}" : "") + "}");
            game.getServer().runCommand("execute as @e[type=wolf] run data modify entity @s Owner set from entity @p UUID");
            context.waitFor(mc -> dogs(mc).size() == 14);
            context.waitTicks(10);
            context.runOnClient(mc -> {
                List<Wolf> all = dogs(mc);
                for (Wolf dog : all) check(nap(dog).pose != null, "a dog already sitting must be lying: " + dog);
                all.sort(Comparator.comparing((Wolf d) -> d.isBaby()).thenComparing(d -> -d.getX()));
                for (int i = 0; i < 14; i++) nap(all.get(i)).pose = new Pose("foreleg" + FRONT[i < 12 ? i % 7 : 0], "hindleg" + BACK[i < 12 ? i % 7 : 1]);
                for (Wolf dog : all) System.out.println("DOG " + (dog.isBaby() ? "puppy " : "") + dog.getX() + " " + nap(dog).pose);
            });
            context.getInput().resizeWindow(1600, 900);
            context.getInput().pressKey(o -> o.keyToggleGui);
            game.getServer().runCommand("gamemode spectator @p");
            double[][] from = {{0, 4.2, -6, 1.5}, {4.5, 2.2, -3.2, 2}, {-4.5, 2.2, -3.2, 2}, {0, 1.3, -3, 1}, {5, 1.8, 0.8, 3}, {-5, 1.8, 0.8, 3}, {0, 1.6, 0.9, 3}};
            for (int i = 0; i < from.length; i++) {
                double[] f = from[i];
                game.getServer().runCommand("execute positioned " + f[0] + " " + (-60 + f[1]) + " " + f[2] + " facing " + f[0] * 0.8 + " -59.7 " + f[3] + " run tp @p ~ ~-1.62 ~ ~ ~");
                context.waitTicks(20);
                context.takeScreenshot("photo-dogs-" + i);
            }
            if (Photo.wanted()) fireside(context, game);
        }
    }

    /** The picture for the gallery: a pack on the rug by the fire. */
    static void fireside(ClientGameTestContext context, TestSingleplayerContext game) {
        for (String c : new String[] {"kill @e[type=wolf]", "tp @p 100 -58 -3", "fill 94 -61 -6 106 -61 6 spruce_planks", "fill 94 -60 6 106 -55 6 stripped_spruce_wood", "fill 94 -60 -6 94 -55 6 oak_planks", "fill 106 -60 -6 106 -55 6 oak_planks",
                "fill 98 -60 5 102 -55 7 bricks", "fill 99 -60 5 101 -59 6 air", "setblock 100 -60 6 campfire", "setblock 99 -60 6 campfire", "setblock 101 -60 6 campfire", "fill 97 -58 4 103 -58 4 spruce_slab[type=top]", "setblock 98 -57 4 potted_fern", "setblock 100 -57 4 candle[candles=3,lit=true]", "setblock 102 -57 4 potted_poppy",
                "fill 95 -60 5 96 -57 5 bookshelf", "fill 104 -60 5 105 -57 5 bookshelf", "setblock 95 -56 5 lantern", "setblock 105 -56 5 lantern", "fill 96 -60 0 104 -60 3 red_carpet", "fill 97 -60 1 103 -60 2 orange_carpet",
                "setblock 95 -60 2 spruce_stairs[facing=west]", "setblock 105 -60 2 spruce_stairs[facing=east]", "setblock 95 -60 4 barrel[facing=up]", "setblock 95 -59 4 lantern", "setblock 105 -60 4 barrel[facing=up]", "setblock 105 -59 4 lantern"}) game.getServer().runCommand(c);
        Object[][] pack = {{98.1, 0.9, 200, "pale", 14, "", "Straight", "SprawledBack"}, {100.2, 2.6, 250, "black", 11, "", "SideL", "SideL"}, {102.3, 1.3, 150, "rusty", 3, "", "Sprawled", "StraightBack"}, {100.1, 0.6, 170, "spotted", 5, ",Age:-24000", "Sprawled", "SprawledBack"}, {98.4, 2.8, 215, "chestnut", 1, ",Age:-24000", "SprawledBack", "Straight"}, {103.4, 2.9, 120, "woods", 9, "", "SkewedL", "Straight"}};
        for (Object[] d : pack) game.getServer().runCommand("summon wolf " + d[0] + " -59.93 " + d[1] + " {NoAI:1b,Sitting:1b,CollarColor:" + d[4] + "b,Rotation:[" + d[2] + "f,0f],variant:\"" + d[3] + "\"" + d[5] + "}");
        game.getServer().runCommand("execute as @e[type=wolf] run data modify entity @s Owner set from entity @p UUID");
        context.waitFor(mc -> dogs(mc).size() == pack.length);
        context.waitTicks(60);
        context.runOnClient(mc -> {
            for (Wolf dog : dogs(mc)) for (Object[] d : pack) if (Math.hypot(dog.getX() - (double) d[0], dog.getZ() - (double) d[1]) < 0.3) nap(dog).pose = new Pose("foreleg" + d[6], "hindleg" + d[7]);
        });
        double[][] from = {{100, -58.3, -2.6, 100, -59.6, 2.4}, {97.2, -58.5, -1.8, 100.6, -59.8, 2}, {103, -58.7, -1.6, 99.8, -59.7, 2}, {100, -59, -1.2, 100.2, -59.7, 2}};
        for (String time : new String[] {"noon", "midnight"}) {
            game.getServer().runCommand("time set " + time);
            for (int i = 0; i < from.length; i++) {
                double[] f = from[i];
                game.getServer().runCommand("execute positioned " + f[0] + " " + f[1] + " " + f[2] + " facing " + f[3] + " " + f[4] + " " + f[5] + " run tp @p ~ ~-1.62 ~ ~ ~");
                context.waitTicks(40);
                context.takeScreenshot("photo-fire-" + time + "-" + i);
            }
        }
    }

    static List<Wolf> dogs(Minecraft mc) {
        List<Wolf> found = new ArrayList<>();
        if (mc.level != null) for (var e : mc.level.entitiesForRendering()) if (e instanceof Wolf w && w.isAlive()) found.add(w);
        return found;
    }

    static Nap nap(Wolf dog) { return ((Nap.Napper) dog).dogslie$nap(); }

    static Pose pose(ClientGameTestContext context) { return context.computeOnClient(mc -> nap(dogs(mc).getFirst()).pose); }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
