package bookofexperience;

import com.mojang.blaze3d.platform.InputConstants;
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

            expect(game, 40, "new book");
            click(context, STORE_1);   expect(game, 39, "store 1");
            click(context, STORE_3);   expect(game, 36, "store 3");
            click(context, STORE_10);  expect(game, 26, "store 10");
            click(context, TAKE_1);    expect(game, 27, "take 1");
            click(context, TAKE_3);    expect(game, 30, "take 3");
            click(context, STORE_30);  expect(game, 0, "store 30");
            click(context, TAKE_30);   expect(game, 30, "take 30");
            click(context, TAKE_10);   expect(game, 40, "take 10");
            click(context, STORE_ALL); expect(game, 0, "store all");
            click(context, TAKE_ALL);  expect(game, 40, "take all");
            click(context, TAKE_ALL);  expect(game, 40, "take all from an empty book");
            click(context, STORE_ALL); expect(game, 0, "store all again");

            // it works from the other hand too
            server.runCommand("item replace entity @p weapon.offhand from entity @p weapon.mainhand");
            server.runCommand("item replace entity @p weapon.mainhand with air");
            server.runCommand("execute as @p run trigger ps_boe set 2");
            context.waitTicks(5);
            expect(game, 1, "off hand");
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
            return new double[] {x * w.getScreenWidth() / w.getGuiScaledWidth(), y * w.getScreenHeight() / w.getGuiScaledHeight()};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.waitTicks(1);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(8);
        context.runOnClient(mc -> { if (mc.gui.screen() != null) throw new AssertionError("the click on line " + line + " did nothing"); });
    }

    /** The player must have this many levels, and what they carry and what the book holds must add up to the 40 levels they started with. */
    static void expect(TestSingleplayerContext game, int levels, String when) {
        game.getServer().runOnServer(s -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            ItemStack book = p.getMainHandItem().isEmpty() ? p.getOffhandItem() : p.getMainHandItem();
            var data = book.get(DataComponents.CUSTOM_DATA);
            int stored = data == null ? -1 : data.copyTag().getIntOr("ps_boe", -1), carried = Math.round(p.experienceProgress * p.getXpNeededForNextLevel());
            for (int l = 0; l < p.experienceLevel; l++) carried += l < 15 ? 7 + 2 * l : l < 30 ? 37 + 5 * (l - 15) : 112 + 9 * (l - 30);
            List<String> lore = new ArrayList<>();
            book.get(DataComponents.LORE).lines().forEach(l -> lore.add(l.getString()));
            String is = when + ": level " + p.experienceLevel + ", carries " + carried + ", stored " + stored + " " + lore;
            System.out.println("BOOK " + is);
            if (p.experienceLevel != levels || Math.abs(carried + stored - 2920) > 1 || !lore.equals(List.of(stored + " Experience Stored"))) throw new AssertionError("expected level " + levels + " after " + is);
        });
    }
}
