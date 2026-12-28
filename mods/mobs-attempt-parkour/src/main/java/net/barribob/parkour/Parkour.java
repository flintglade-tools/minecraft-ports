package net.barribob.parkour;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.slf4j.LoggerFactory;

public class Parkour implements ModInitializer {
    public record AiInfo(int priority, String mobId) {}

    public record Config(List<AiInfo> data, String configVersion) {}

    private static final Config DEFAULTS = new Config(List.of(
            new AiInfo(1, "minecraft:zombie"), new AiInfo(1, "minecraft:zombie_villager"), new AiInfo(1, "minecraft:zombified_piglin"),
            new AiInfo(1, "minecraft:silverfish"), new AiInfo(1, "minecraft:endermite"), new AiInfo(1, "minecraft:enderman"),
            new AiInfo(1, "minecraft:wither_skeleton"), new AiInfo(1, "minecraft:skeleton"), new AiInfo(2, "minecraft:spider"),
            new AiInfo(2, "minecraft:cave_spider"), new AiInfo(1, "minecraft:pillager"), new AiInfo(1, "minecraft:vindicator"),
            new AiInfo(3, "minecraft:illusioner"), new AiInfo(2, "minecraft:witch"), new AiInfo(0, "minecraft:iron_golem"),
            new AiInfo(3, "minecraft:creeper")), "0.2.1");

    /** Which mobs jump, and how much jumping matters next to the other things they do. */
    public static Map<String, Integer> mobs;

    @Override
    public void onInitialize() {
        mobs = load(FabricLoader.getInstance().getConfigDir().resolve("mobs_attempt_parkour/config.json"));
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (!(entity instanceof Mob mob)) return;
            Integer priority = mobs.get(EntityType.getKey(mob.getType()).toString());
            if (priority != null) mob.getGoalSelector().addGoal(priority, new JumpToTargetGoal(mob));
        });
    }

    public static Map<String, Integer> load(Path file) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Config config = DEFAULTS;
        try {
            if (Files.exists(file)) config = gson.fromJson(Files.readString(file), Config.class);
            else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, gson.toJson(DEFAULTS));
            }
            return byId(config);
        } catch (IOException | RuntimeException e) {
            LoggerFactory.getLogger("Mobs Attempt Parkour").error("Could not use {}, so the usual mobs jump", file, e);
            return byId(DEFAULTS);
        }
    }

    private static Map<String, Integer> byId(Config config) {
        return config.data.stream().collect(Collectors.toMap(AiInfo::mobId, AiInfo::priority, (a, b) -> b));
    }
}
