package me.ichun.mods.dogslie.check;

import java.util.function.Function;
import java.util.function.Predicate;
import me.ichun.mods.dogslie.Nap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Plays the mod in a NeoForge client: a dog lies down, gets up for its owner, and one that was already sitting is lying. */
@Mod(value = "dogslie_check", dist = Dist.CLIENT)
public class NapCheck {
    public NapCheck() {
        Thread t = new Thread(() -> {
            try {
                play();
                System.out.println("CHECK passed");
            } catch (Throwable e) {
                e.printStackTrace();
                System.out.println("CHECK failed: " + e);
            }
            Minecraft.getInstance().execute(Minecraft.getInstance()::stop);
        }, "check");
        t.setDaemon(true);
        t.start();
    }

    static void play() throws Exception {
        until(300, "the title screen", mc -> mc.gui != null && mc.gui.screen() instanceof TitleScreen);
        on(mc -> { mc.gui.setScreen(IConfigScreenFactory.getForMod(ModList.get().getModContainerById("dogslie").orElseThrow().getModInfo()).orElseThrow().createScreen(null, mc.gui.screen())); return 0; });
        Thread.sleep(2000);
        shot("settings");
        on(mc -> { mc.gui.setScreen(new TitleScreen()); return 0; });
        on(mc -> {
            mc.createWorldOpenFlows().createFreshLevel("check", new LevelSettings("check", GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT),
                    WorldOptions.testWorldWithRandomSeed(), WorldPresets::createTestWorldDimensions, mc.gui.screen());
            return 0;
        });
        until(180, "the world", mc -> mc.level != null && mc.player != null && mc.gui.screen() == null);
        run("time set noon", "execute as @p at @s run tp @s ~ ~ ~ 0 10", "execute at @p run summon wolf ~ ~ ~6 {NoAI:1b,Tags:[\"first\"]}", "data modify entity @e[type=wolf,limit=1] Owner set from entity @p UUID");
        until(20, "a dog", mc -> dog(mc) != null);
        Thread.sleep(1000);
        run("data modify entity @e[type=wolf,limit=1] Sitting set value 1b");
        Thread.sleep(5000);
        if (on(mc -> lying(mc))) throw new AssertionError("it must sit for a while first");
        until(30, "the dog to lie down", NapCheck::lying);
        shot("lying");
        run("execute at @e[type=wolf,limit=1] run tp @p ~ ~ ~-2 0 40");
        until(5, "the dog to get up for its owner", mc -> !lying(mc));
        shot("up");
        run("kill @e[type=wolf]", "execute at @p run summon wolf ~1 ~ ~3 {NoAI:1b,Sitting:1b,CollarColor:14b,Rotation:[150f,0f]}", "execute at @p run summon wolf ~-1 ~ ~3 {NoAI:1b,Sitting:1b,Age:-24000,CollarColor:11b,Rotation:[200f,0f]}");
        until(20, "a dog that was already sitting to be lying", NapCheck::lying);
        Thread.sleep(1500);
        shot("already");
    }

    static Wolf dog(Minecraft mc) {
        if (mc.level != null) for (var e : mc.level.entitiesForRendering()) if (e instanceof Wolf w && w.isAlive()) return w;
        return null;
    }

    static boolean lying(Minecraft mc) { return dog(mc) instanceof Nap.Napper n && n.dogslie$nap().pose != null; }

    static void run(String... commands) throws Exception {
        on(mc -> {
            var server = mc.getSingleplayerServer();
            server.execute(() -> { for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c); });
            return 0;
        });
    }

    static void shot(String name) throws Exception {
        on(mc -> { Screenshot.grab(mc, false); return 0; });
        System.out.println("CHECK picture: " + name);
        Thread.sleep(1200);
    }

    static <T> T on(Function<Minecraft, T> what) throws Exception { return Minecraft.getInstance().submit(() -> what.apply(Minecraft.getInstance())).get(); }

    static void until(int seconds, String what, Predicate<Minecraft> so) throws Exception {
        for (long end = System.currentTimeMillis() + seconds * 1000L; System.currentTimeMillis() < end; Thread.sleep(250))
            if (Minecraft.getInstance() != null && on(so::test)) { System.out.println("CHECK " + what); return; }
        throw new AssertionError("waited " + seconds + " seconds for " + what);
    }
}
