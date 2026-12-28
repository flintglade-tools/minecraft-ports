package me.ichun.mods.dogslie.fabric;

import me.ichun.mods.dogslie.LetSleepingDogsLie;
import net.fabricmc.api.ClientModInitializer;

public class LetSleepingDogsLieFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() { LetSleepingDogsLie.init(); }
}
