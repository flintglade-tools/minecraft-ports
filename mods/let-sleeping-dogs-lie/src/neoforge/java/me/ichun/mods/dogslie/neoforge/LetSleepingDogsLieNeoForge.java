package me.ichun.mods.dogslie.neoforge;

import me.ichun.mods.dogslie.LetSleepingDogsLie;
import me.ichun.mods.dogslie.ModConfig;
import me.shedaniel.autoconfig.AutoConfigClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "dogslie", dist = Dist.CLIENT)
public class LetSleepingDogsLieNeoForge {
    public LetSleepingDogsLieNeoForge(ModContainer mod) {
        LetSleepingDogsLie.init();
        mod.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (m, parent) -> AutoConfigClient.getConfigScreen(ModConfig.class, parent).get());
    }
}
