package me.ichun.mods.dogslie;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;

public class LetSleepingDogsLie {
    public static ModConfig config;

    public static void init() { config = AutoConfig.register(ModConfig.class, Toml4jConfigSerializer::new).getConfig(); }
}
