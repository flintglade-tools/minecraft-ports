package photo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/** Gallery pictures from an ordinary world. Only runs when PHOTOS is set. */
public final class Photo implements AutoCloseable {
    public final ClientGameTestContext context;
    public final TestSingleplayerContext game;

    public static boolean wanted() { return "1".equals(System.getenv("PHOTOS")); }

    public Photo(ClientGameTestContext context, String seed) {
        this.context = context;
        game = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setSeed(seed);
            s.setGameMode(SelectedGameMode.CREATIVE);
            s.setAllowCommands(true);
        }).create();
        context.runOnClient(mc -> { mc.options.renderDistance().set(8); mc.options.fov().set(70); });
        run("gamerule advance_time false", "gamerule advance_weather false", "gamerule spawn_mobs false", "gamerule send_command_feedback false",
            "time set noon", "weather clear", "difficulty normal", "gamemode spectator @p");
        context.getInput().resizeWindow(1600, 900);
        hud(false);
    }

    public void run(String... commands) { for (String c : commands) game.getServer().runCommand(c); }

    /** Shows or hides hearts, hotbar, hand and chat. */
    public void hud(boolean shown) {
        if (context.computeOnClient(mc -> mc.gui.hud.isHidden()) == shown) { context.getInput().pressKey(o -> o.keyToggleGui); context.waitTicks(2); }
    }

    public BlockPos structure(String id) {
        return game.getServer().computeOnServer(s -> {
            var level = s.overworld();
            var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.parse(id)));
            BlockPos p = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), BlockPos.ZERO, 100, false).getFirst();
            System.out.println("PHOTO " + id + " at " + p);
            return p;
        });
    }

    public BlockPos biome(String id) { return biome(id, BlockPos.ZERO); }

    public BlockPos biome(String id, BlockPos near) {
        BlockPos p = game.getServer().computeOnServer(s -> s.overworld().findClosestBiome3d((Holder<Biome> b) -> b.is(Identifier.parse(id)), near, 6400, 32, 64).getFirst());
        System.out.println("PHOTO " + id + " at " + p);
        return p;
    }

    /** Goes there, waits for the land, and returns the ground. */
    public BlockPos ground(int x, int z) {
        run("tp @p " + x + " 200 " + z);
        settle();
        return surface(x, z);
    }

    public BlockPos surface(int x, int z) {
        return game.getServer().computeOnServer(s -> s.overworld().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)));
    }

    /** Waits until the land around the player is there, then a little longer for it to be drawn. */
    public void settle() {
        for (int t = 0; t < 1200; t += 20) {
            context.waitTicks(20);
            boolean there = context.computeOnClient(mc -> {
                int x = mc.player.blockPosition().getX() >> 4, z = mc.player.blockPosition().getZ() >> 4;
                for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) if (!mc.level.getChunkSource().hasChunk(x + dx, z + dz)) return false;
                return true;
            });
            if (there) break;
        }
        context.waitTicks(160);
    }

    /** Puts the eyes at the first point, looking at the second. */
    public void from(double x, double y, double z, double toX, double toY, double toZ) {
        run("execute positioned " + x + " " + y + " " + z + " facing " + toX + " " + toY + " " + toZ + " run tp @p ~ ~-1.62 ~ ~ ~");
    }

    public void take(String name) { context.takeScreenshot(name); }

    /** Pictures from the most open spots in a cave, looking along the longest view. */
    public void vista(BlockPos middle, int radius, Predicate<Holder<Biome>> where, int pictures, String name) {
        List<double[]> best = game.getServer().computeOnServer(s -> {
            var level = s.overworld();
            List<double[]> found = new ArrayList<>();
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-radius, -30, -radius), middle.offset(radius, 40, radius))) {
                if ((p.getX() & 3) != 0 || (p.getZ() & 3) != 0 || (p.getY() & 1) != 0 || !level.getBlockState(p).isAir() || level.canSeeSky(p) || !where.test(level.getBiome(p))) continue;
                for (int yaw = 0; yaw < 360; yaw += 30) {
                    double open = 0;
                    for (int turn = -30; turn <= 30; turn += 15) {
                        double a = Math.toRadians(yaw + turn), x = p.getX() + 0.5, y = p.getY() + 0.5, z = p.getZ() + 0.5;
                        int d = 0;
                        while (d < 40 && level.getBlockState(BlockPos.containing(x, y, z)).isAir()) { x -= Math.sin(a); y -= 0.15; z += Math.cos(a); d++; }
                        open += Math.min(d, 28);
                    }
                    found.add(new double[] {open, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, yaw});
                }
            }
            found.sort((a, b) -> Double.compare(b[0], a[0]));
            List<double[]> apart = new ArrayList<>();
            for (double[] f : found)
                if (apart.size() < pictures && apart.stream().allMatch(o -> Math.hypot(o[1] - f[1], o[3] - f[3]) > 14 || Math.abs(o[4] - f[4]) > 80)) apart.add(f);
            return apart;
        });
        int i = 0;
        for (double[] b : best) {
            run("tp @p " + b[1] + " " + b[2] + " " + b[3] + " " + b[4] + " 9");
            settle();
            take("photo-" + name + "-" + i++);
        }
    }

    @Override
    public void close() { hud(true); context.getInput().resizeWindow(854, 480); game.close(); }
}
