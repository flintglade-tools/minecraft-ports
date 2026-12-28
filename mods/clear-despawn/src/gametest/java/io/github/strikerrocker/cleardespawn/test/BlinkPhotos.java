package io.github.strikerrocker.cleardespawn.test;

import io.github.strikerrocker.cleardespawn.ClearDespawn;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import photo.Photo;

/** Frames for a short moving picture: dropped items that start to blink. */
public class BlinkPhotos implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Photo.wanted()) return;
        try (Photo photo = new Photo(context, "blink")) {
            BlockPos b = photo.biome("minecraft:cherry_grove"), g = photo.ground(b.getX(), b.getZ());
            photo.from(g.getX() + 0.5, g.getY() + 1.6, g.getZ() - 3.5, g.getX() + 0.5, g.getY() + 0.3, g.getZ() + 0.5);
            photo.settle();
            String[] items = {"diamond_sword", "golden_apple", "diamond", "ender_pearl", "netherite_pickaxe"};
            for (int i = 0; i < items.length; i++)
                photo.run("summon item " + (g.getX() + 0.5 + (i - 2) * 0.9) + " " + (g.getY() + 1.5) + " " + (g.getZ() + 0.5) + " {Item:{id:\"minecraft:" + items[i] + "\",count:1},Motion:[0.0,0.0,0.0],PickupDelay:32767}");
            context.waitTicks(40);
            context.runOnClient(mc -> ClearDespawn.config.despawnTime = 40 + 20 * 5);
            for (int i = 0; i < 80; i++) {
                context.takeScreenshot(TestScreenshotOptions.of("frame").withSize(960, 540));
                context.waitTick();
            }
        }
    }
}
