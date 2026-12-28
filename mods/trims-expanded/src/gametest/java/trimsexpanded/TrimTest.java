package trimsexpanded;

import java.util.List;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;

/** Uses every new material and pattern at the smithing table, then looks at them on armor stands and in the inventory. */
public class TrimTest implements FabricClientGameTest {
    static final String[] PATTERNS = {"danger", "drip", "heart", "margin", "plated", "pride", "shell", "suspicious", "verdant"};
    static final Item[] TEMPLATES = {Items.DANGER_POTTERY_SHERD, Items.BURN_POTTERY_SHERD, Items.HEART_POTTERY_SHERD, Items.BLADE_POTTERY_SHERD, Items.FRIEND_POTTERY_SHERD, Items.ARMS_UP_POTTERY_SHERD, Items.EXPLORER_POTTERY_SHERD, Items.HEARTBREAK_POTTERY_SHERD, Items.SNORT_POTTERY_SHERD};
    static final String[] ARMOR = {"diamond", "netherite", "iron", "golden", "copper", "chainmail"};
    static final Item[] BASES = {Items.IRON_CHESTPLATE, Items.NETHERITE_BOOTS, Items.LEATHER_HELMET, Items.ELYTRA};

    @Override
    public void runTest(ClientGameTestContext context) {
        List<String> materials = TrimsExpanded.MATERIALS.values().stream().sorted().toList();
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            var server = game.getServer();
            int made = server.computeOnServer(s -> {
                int n = 0;
                for (var material : TrimsExpanded.MATERIALS.entrySet()) for (int p = 0; p < PATTERNS.length; p++) for (Item base : BASES) {
                    var input = new SmithingRecipeInput(new ItemStack(TEMPLATES[p]), new ItemStack(base), new ItemStack(material.getKey()));
                    var recipe = s.getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, s.overworld()).orElseThrow(() -> new AssertionError("no recipe for " + input));
                    var trim = recipe.value().assemble(input).get(DataComponents.TRIM);
                    if (trim == null || !trim.material().is(id(material.getValue())) || !trim.pattern().is(id(PATTERNS[p]))) throw new AssertionError(input + " gave " + trim);
                    n++;
                }
                // a template from diamonds, the sherd and its block
                var d = new ItemStack(Items.DIAMOND);
                var grid = CraftingInput.of(3, 3, List.of(d, new ItemStack(Items.DANGER_POTTERY_SHERD), d, d, new ItemStack(Items.MOSSY_COBBLESTONE), d, d, d, d));
                var template = s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, s.overworld()).orElseThrow(() -> new AssertionError("no template recipe")).value().assemble(grid);
                if (template.getCount() != 2 || !template.is(Items.DANGER_POTTERY_SHERD) || template.get(DataComponents.ITEM_MODEL) == null) throw new AssertionError("template: " + template);
                if (s.getAdvancements().get(id("adventure/craft_hidden_armor_trim")) == null) throw new AssertionError("no advancement");
                return n;
            });
            System.out.println("TRIMS " + made + " combinations, template " + context.computeOnClient(mc -> new ItemStack(Items.COAL).get(DataComponents.PROVIDES_TRIM_MATERIAL)));

            context.getInput().resizeWindow(1600, 900);
            for (String c : new String[] {"gamemode creative @p", "time set noon", "gamerule spawn_mobs false", "fill -14 -61 -4 14 -61 14 smooth_quartz", "fill -14 -60 9 14 -48 9 gray_concrete", "fill -14 -61 -36 14 -61 -27 smooth_quartz", "fill -14 -60 -26 14 -50 -26 gray_concrete"}) server.runCommand(c);
            for (int i = 0; i < 16; i++) {
                String m = materials.get(i), p = PATTERNS[i % 9], a = ARMOR[i % 6];
                server.runCommand("summon armor_stand " + ((i % 8) * 1.6 - 5.6) + " " + (i < 8 ? -60 : -57.7) + " " + (i < 8 ? 3 : 4) + " {NoGravity:1b,Rotation:[180f,0f],ShowArms:1b,NoBasePlate:1b,equipment:{" + String.join(",", List.of(
                        part("head", a + "_helmet", m, p), part("chest", a + "_chestplate", m, p), part("legs", a + "_leggings", m, p), part("feet", a + "_boots", m, p))) + "}}");
            }
            for (int i = 0; i < 9; i++) server.runCommand("summon armor_stand " + (i * 1.3 - 5.2) + " -60 -30 {NoGravity:1b,NoBasePlate:1b,equipment:{" + part("chest", "elytra", materials.get(i + 3), PATTERNS[i]) + "}}");
            server.runCommand("execute positioned 0 -57.6 -5 facing 0 -57.75 3 run tp @p ~ ~-1.62 ~ ~ ~");
            context.getInput().pressKey(o -> o.keyToggleGui);
            context.runOnClient(mc -> mc.options.fov().set(50));
            context.waitTicks(160);
            context.takeScreenshot("photo-armor");
            server.runCommand("execute positioned -1.6 -58.4 -1 facing -1.6 -58.95 3 run tp @p ~ ~-1.62 ~ ~ ~");
            context.waitTicks(40);
            context.takeScreenshot("photo-armor-close");
            server.runCommand("execute positioned 0 -58.8 -36.6 facing 0 -59.1 -30 run tp @p ~ ~-1.62 ~ ~ ~");
            context.waitTicks(80);
            context.takeScreenshot("photo-elytra");
            context.getInput().pressKey(o -> o.keyToggleGui);

            IntStream.range(0, 16).forEach(i -> server.runCommand("item replace entity @p container." + (i + 9) + " with " + item(ARMOR[i % 6] + new String[] {"_helmet", "_chestplate", "_leggings", "_boots"}[i % 4], materials.get(i), "danger")));
            for (int i = 0; i < 9; i++) server.runCommand("item replace entity @p container." + (i + 25) + " with " + (i < 5 ? item("elytra", materials.get(i * 3), "heart") : item("leather_chestplate", materials.get(i), "heart")));
            for (int i = 0; i < 9; i++) server.runCommand("item replace entity @p hotbar." + i + " with danger_pottery_sherd[item_model=\"trimsexpanded:" + PATTERNS[i] + "_armor_trim_smithing_template\"]");
            server.runCommand("gamemode survival @p");
            context.runOnClient(mc -> mc.options.fov().set(70));
            context.waitTicks(400);
            context.getInput().pressKey(o -> o.keyInventory);
            context.getInput().setCursorPos(5, 5);
            context.waitTicks(20);
            context.takeScreenshot("photo-icons");
            context.getInput().pressKey(o -> o.keyInventory);
            context.getInput().resizeWindow(854, 480);
        }
    }

    static Identifier id(String path) { return Identifier.fromNamespaceAndPath("trimsexpanded", path); }

    static String part(String slot, String item, String material, String pattern) {
        return slot + ":{id:\"minecraft:" + item + "\",components:{\"minecraft:trim\":{material:\"trimsexpanded:" + material + "\",pattern:\"trimsexpanded:" + pattern + "\"}}}";
    }

    static String item(String item, String material, String pattern) { return item + "[trim={material:\"trimsexpanded:" + material + "\",pattern:\"trimsexpanded:" + pattern + "\"}]"; }
}
