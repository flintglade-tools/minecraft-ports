package photo;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
        context.runOnClient(mc -> { mc.options.renderDistance().set(12); mc.options.fov().set(70); });
        run("gamerule advance_time false", "gamerule advance_weather false", "gamerule spawn_mobs false", "gamerule send_command_feedback false",
            "time set noon", "weather clear", "difficulty normal", "gamemode spectator @p");
        hud();
    }

    public void run(String... commands) { for (String c : commands) game.getServer().runCommand(c); }

    /** Shows or hides hearts, hotbar, hand and chat. */
    public void hud() { context.getInput().pressKey(o -> o.keyToggleGui); }

    public BlockPos structure(String id) {
        return game.getServer().computeOnServer(s -> {
            var level = s.overworld();
            var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.parse(id)));
            BlockPos p = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), BlockPos.ZERO, 100, false).getFirst();
            System.out.println("PHOTO " + id + " at " + p);
            return p;
        });
    }

    public BlockPos biome(String id) {
        BlockPos p = game.getServer().computeOnServer(s -> s.overworld().findClosestBiome3d((Holder<net.minecraft.world.level.biome.Biome> b) -> b.is(Identifier.parse(id)), BlockPos.ZERO, 6400, 32, 64).getFirst());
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

    public void settle() {
        context.waitTicks(40);
        game.getConnection().waitForChunksRender();
        context.waitTicks(20);
    }

    public void from(double x, double y, double z, double toX, double toY, double toZ) {
        run("execute positioned " + x + " " + y + " " + z + " facing " + toX + " " + toY + " " + toZ + " run tp @p ~ ~ ~ ~ ~");
    }

    public void take(String name) { context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1600, 900)); }

    @Override
    public void close() { hud(); game.close(); }
}
