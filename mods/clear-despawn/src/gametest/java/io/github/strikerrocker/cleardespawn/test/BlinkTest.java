package io.github.strikerrocker.cleardespawn.test;

import io.github.strikerrocker.cleardespawn.ClearDespawn;
import io.github.strikerrocker.cleardespawn.HiddenItemState;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.item.ItemEntity;

/** Drops an item in a real client and checks that it is steady at first and blinks near the end. */
public class BlinkTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runCommand("tp @p 0 -60 0 0 20");
            game.getServer().runCommand("summon item 0 -59 2 {Item:{id:\"minecraft:diamond_sword\",count:1},NoGravity:1b,PickupDelay:32767}");
            game.getConnection().waitForChunksRender();
            context.waitFor(mc -> item(mc) != null);
            context.waitTicks(20);

            for (int i = 0; i < 40; i++) {
                check(!hidden(context), "a fresh item must not blink");
                context.waitTick();
            }
            context.takeScreenshot("cleardespawn-steady");

            int age = context.computeOnClient(mc -> item(mc).getAge());
            context.runOnClient(mc -> ClearDespawn.config.despawnTime = age + 200);
            boolean sawHidden = false, sawShown = false;
            for (int i = 0; i < 160; i++) {
                boolean h = hidden(context);
                if (h && !sawHidden) context.takeScreenshot("cleardespawn-blink-off");
                if (!h && !sawShown) context.takeScreenshot("cleardespawn-blink-on");
                sawHidden |= h;
                sawShown |= !h;
                context.waitTick();
            }
            check(sawHidden && sawShown, "an item about to despawn must blink, hidden=" + sawHidden + " shown=" + sawShown);
        }
    }

    private static ItemEntity item(Minecraft mc) {
        if (mc.level == null) return null;
        for (var e : mc.level.entitiesForRendering()) if (e instanceof ItemEntity i) return i;
        return null;
    }

    private static boolean hidden(ClientGameTestContext context) {
        return context.computeOnClient(mc -> {
            ItemEntity e = item(mc);
            return ((HiddenItemState) mc.getEntityRenderDispatcher().extractEntity(e, 0f)).cleardespawn$isHidden();
        });
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
