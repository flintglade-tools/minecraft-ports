package io.github.strikerrocker.cleardespawn;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.fabricmc.api.ClientModInitializer;

public class ClearDespawn implements ClientModInitializer {
    public static final String MOD_ID = "cleardespawn";
    public static ModConfig config;

    @Override
    public void onInitializeClient() {
        config = AutoConfig.register(ModConfig.class, Toml4jConfigSerializer::new).getConfig();
    }
}
