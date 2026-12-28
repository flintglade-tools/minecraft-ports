package bookofexperience;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** Crafts the book, opens it, and stores and takes experience by clicking every line on the page. */
public class BookTest implements FabricClientGameTest {
    /** Lines of the page, counted from the top. */
    static final int TAKE_1 = 1, TAKE_3 = 2, TAKE_10 = 3, TAKE_30 = 4, TAKE_ALL = 5, STORE_1 = 8, STORE_3 = 9, STORE_10 = 10, STORE_30 = 11, STORE_ALL = 12;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getConnection().waitForChunksRender();
            var server = game.getServer();
            server.runCommand("gamemode survival @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule spawn_mobs false");
            server.runOnServer(s -> {
                ItemStack a = new ItemStack(Items.AMETHYST_SHARD), e = new ItemStack(Items.EMERALD), g = new ItemStack(Items.GOLD_INGOT);
                var grid = CraftingInput.of(3, 3, List.of(a, e, a.copy(), g, new ItemStack(Items.BOOK), g.copy(), a.copy(), e.copy(), a.copy()));
                var recipe = s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, s.overworld()).orElseThrow(() -> new AssertionError("no recipe"));
                s.getPlayerList().getPlayers().getFirst().setItemSlot(EquipmentSlot.MAINHAND, recipe.value().assemble(grid));
            });
            server.runCommand("xp set @p 40 levels");
            context.waitTicks(10);
            context.getInput().resizeWindow(1600, 900);
            context.waitTicks(5);
            open(context);
            context.takeScreenshot("photo-page");
            context.setScreen(() -> null);
            context.waitTicks(5);

            expect(game, 40, 0, "new book");
            click(context, STORE_1);   expect(game, 39, 193, "store 1");
            click(context, STORE_3);   expect(game, 36, 718, "store 3");
            click(context, STORE_10);  expect(game, 26, 1923, "store 10");
            click(context, TAKE_1);    expect(game, 27, 1831, "take 1");
            click(context, TAKE_3);    expect(game, 30, 1525, "take 3");
            click(context, STORE_30);  expect(game, 0, 2920, "store 30");
            click(context, TAKE_30);   expect(game, 30, 1525, "take 30");
            click(context, TAKE_10);   expect(game, 40, 0, "take 10");
            click(context, STORE_ALL); expect(game, 0, 2920, "store all");
            click(context, TAKE_ALL);  expect(game, 40, 0, "take all");
            click(context, TAKE_ALL);  expect(game, 40, 0, "take all from an empty book");
            click(context, STORE_ALL); expect(game, 0, 2920, "store all again");

            // it works from the other hand too
            server.runCommand("item replace entity @p weapon.offhand from entity @p weapon.mainhand");
            server.runCommand("item replace entity @p weapon.mainhand with air");
            server.runCommand("execute as @p run trigger ps_boe set 2");
            context.waitTicks(5);
            expect(game, 1, 2913, "off hand");
            context.getInput().pressKey(o -> o.keyInventory);
            context.waitTicks(10);
            context.takeScreenshot("photo-inventory");
            System.out.println("BOOK every line of the page works");
        }
    }

    static void open(ClientGameTestContext context) {
        context.getInput().pressKey(o -> o.keyUse);
        context.waitForScreen(BookViewScreen.class);
        context.waitTicks(3);
    }

    /** Opens the book and clicks one line, which closes it again. */
    static void click(ClientGameTestContext context, int line) {
        open(context);
        double[] at = context.computeOnClient(mc -> {
            var w = mc.getWindow();
            double x = (w.getGuiScaledWidth() - 192) / 2 + 36 + 58, y = 2 + 30 + line * 9 + 4;
            System.out.println("CLICK line " + line + ", window " + w.getScreenWidth() + "x" + w.getScreenHeight() + ", gui " + w.getGuiScaledWidth() + "x" + w.getGuiScaledHeight());
            return new double[] {x * w.getScreenWidth() / w.getGuiScaledWidth(), y * w.getScreenHeight() / w.getGuiScaledHeight()};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.waitTicks(1);
        context.getInput().pressMouse(0);
        context.waitTicks(8);
        context.takeScreenshot("click-" + line);
        context.runOnClient(mc -> { if (mc.gui.screen() != null) throw new AssertionError("the click on line " + line + " left " + mc.gui.screen() + " open: " + mc.gui.screen().getTitle().getString() + " " + mc.gui.screen().getNarrationMessage().getString()); });
    }

    static void expect(TestSingleplayerContext game, int levels, int stored, String when) {
        game.getServer().runOnServer(s -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            ItemStack book = p.getMainHandItem().isEmpty() ? p.getOffhandItem() : p.getMainHandItem();
            var data = book.get(DataComponents.CUSTOM_DATA);
            int in = data == null ? -1 : data.copyTag().getIntOr("ps_boe", -1);
            List<String> lore = new ArrayList<>();
            book.get(DataComponents.LORE).lines().forEach(l -> lore.add(l.getString()));
            System.out.println("BOOK " + when + ": level " + p.experienceLevel + " + " + p.experienceProgress + ", stored " + in + " " + lore);
            if (p.experienceLevel != levels || in != stored || !lore.equals(List.of(stored + " Experience Stored"))) throw new AssertionError(when + ": expected level " + levels + " and " + stored);
        });
    }
}
