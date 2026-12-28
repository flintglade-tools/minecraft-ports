package me.ichun.mods.dogslie;

import java.util.ArrayList;
import java.util.List;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "letsleepingdogslie")
public class ModConfig implements ConfigData {
    public enum GetsUpFor { NOBODY, OWNER, PLAYERS, ANY_LIVING_ENTITY }

    public boolean dogsSpawnLying = true;
    @ConfigEntry.Gui.Tooltip
    public int timeBeforeLie = 15 * 20;
    public double rangeBeforeGettingUp = 3;
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public GetsUpFor getsUpFor = GetsUpFor.OWNER;
    public boolean playSoundWhenLieStateChanges = true;
    @ConfigEntry.Gui.Tooltip
    public List<String> enabledPoses = new ArrayList<>(Pose.NAMES);
}
