package mobcaptains;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import photo.Photo;

public class CaptainPhotos implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Photo.wanted()) return;
        try (Photo photo = new Photo(context, "captains")) {
            photo.run("function ps-mob:_/config/swift_spawn");
            for (String biome : new String[] {"minecraft:plains", "minecraft:badlands", "minecraft:cherry_grove"}) {
                BlockPos b = photo.biome(biome), g = photo.ground(b.getX(), b.getZ());
                String[] mobs = {"creeper", "vindicator", "ravager", "witch", "husk"};
                photo.run("gamemode creative @p");
                photo.from(g.getX(), g.getY() + 1.5, g.getZ() - 8, g.getX(), g.getY() + 1, g.getZ());
                for (int i = 0; i < mobs.length; i++) {
                    BlockPos at = photo.surface(g.getX() + (i - 2) * 3, g.getZ() + Math.abs(i - 2));
                    photo.run("summon " + mobs[i] + " " + at.getX() + " " + at.getY() + " " + at.getZ() + " {NoAI:1b,Rotation:[180f,0f]}");
                    photo.context.waitTicks(45);
                }
                photo.settle();
                photo.take("photo-captains-" + biome.substring(10));
                photo.run("kill @e[type=!player]", "gamemode spectator @p");
            }
        }
    }
}
