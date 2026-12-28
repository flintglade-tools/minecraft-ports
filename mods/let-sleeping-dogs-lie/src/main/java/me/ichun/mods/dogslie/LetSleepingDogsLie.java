package me.ichun.mods.dogslie;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.fabricmc.api.ClientModInitializer;

public class LetSleepingDogsLie implements ClientModInitializer {
    public static ModConfig config;

    @Override
    public void onInitializeClient() {
        config = AutoConfig.register(ModConfig.class, Toml4jConfigSerializer::new).getConfig();
    }
}
