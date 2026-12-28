package anytag;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** Crafts tags, names them, hangs them over chests by hand, and takes them down with both mouse buttons. */
public class TagTest implements FabricClientGameTest {
    static final String[] NAMES = {"Ores", "Food", "Redstone", "Don't open"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            var server = game.getServer();
            for (String c : new String[] {"gamemode survival @p", "time set noon", "gamerule spawn_mobs false", "fill -7 -61 -2 7 -61 4 spruce_planks", "fill -7 -60 4 7 -56 4 oak_planks", "fill -7 -60 4 -7 -56 4 oak_log", "fill 7 -60 4 7 -56 4 oak_log", "fill -7 -56 4 7 -56 4 oak_log[axis=x]"}) server.runCommand(c);
            for (int i = 0; i < 4; i++) {
                double x = 4.5 - i * 3;
                server.runCommand("setblock " + (int) Math.floor(x) + " -60 3 chest[facing=north]");
                String name = NAMES[i];
                server.runOnServer(s -> {
                    var grid = CraftingInput.of(1, 2, List.of(new ItemStack(Items.NAME_TAG), new ItemStack(Items.OAK_SIGN)));
                    ItemStack tag = s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, s.overworld()).orElseThrow(() -> new AssertionError("no recipe")).value().assemble(grid);
                    tag.set(DataComponents.CUSTOM_NAME, Component.literal(name));
                    s.getPlayerList().getPlayers().getFirst().getInventory().setItem(0, tag);
                });
                aim(context, game, x, -58.2, 4, 3);
                context.getInput().pressKey(o -> o.keyUse);
                context.waitTicks(10);
                int n = i + 1;
                server.runOnServer(s -> {
                    var tags = all(s.overworld(), Interaction.class);
                    check(tags.size() == n && tags.stream().anyMatch(e -> e.getCustomName() != null && e.getCustomName().getString().equals(name)), "tag " + name + " must hang: " + tags);
                    check(s.getPlayerList().getPlayers().getFirst().getInventory().getItem(0).isEmpty(), "the tag must be used up");
                });
            }
            server.runCommand("item replace entity @p hotbar.0 with firework_rocket[custom_model_data={floats:[9380001]},custom_name=\"Anytag\"]");
            context.getInput().resizeWindow(1600, 900);
            server.runCommand("execute positioned 0 -58.3 -4.2 facing 0 -58.5 4 run tp @p ~ ~-1.62 ~ ~ ~");
            context.waitTicks(60);
            context.takeScreenshot("photo-item");
            context.getInput().pressKey(o -> o.keyToggleGui);
            context.waitTicks(5);
            context.takeScreenshot("photo-tags");
            context.getInput().pressKey(o -> o.keyToggleGui);
            context.getInput().resizeWindow(854, 480);
            server.runCommand("clear @p");

            aim(context, game, 4.5, -58.1, 4, 2.5);
            context.getInput().pressKey(o -> o.keyUse);
            context.waitTicks(5);
            server.runOnServer(s -> check(dropped(s.overworld(), Items.FIREWORK_ROCKET, "Ores"), "right click must drop the tag: " + all(s.overworld(), ItemEntity.class)));
            aim(context, game, 1.5, -58.1, 4, 2.5);
            context.getInput().pressKey(o -> o.keyAttack);
            context.waitTicks(5);
            server.runOnServer(s -> {
                check(dropped(s.overworld(), Items.NAME_TAG, "Food"), "left click must drop a name tag: " + all(s.overworld(), ItemEntity.class));
                check(all(s.overworld(), Interaction.class).size() == 2, "two tags must be left");
            });
            System.out.println("TAGS hung, read and taken down");
        }
    }

    static void aim(ClientGameTestContext context, TestSingleplayerContext game, double x, double y, double z, double back) {
        game.getServer().runCommand("execute positioned " + x + " -58.38 " + (z - back) + " facing " + x + " " + y + " " + z + " run tp @p ~ -60 ~ ~ ~");
        context.waitTicks(10);
    }

    static <T extends Entity> List<T> all(ServerLevel level, Class<T> kind) {
        List<T> found = new java.util.ArrayList<>();
        for (Entity e : level.getAllEntities()) if (kind.isInstance(e)) found.add(kind.cast(e));
        return found;
    }

    static boolean dropped(ServerLevel level, net.minecraft.world.item.Item item, String name) {
        return all(level, ItemEntity.class).stream().anyMatch(e -> e.getItem().is(item) && e.getItem().getHoverName().getString().equals(name))
                || level.players().stream().anyMatch(p -> { for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).is(item) && p.getInventory().getItem(i).getHoverName().getString().equals(name)) return true; return false; });
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
}
