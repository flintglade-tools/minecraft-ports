package me.ichun.mods.dogslie.mixin;

import me.ichun.mods.dogslie.Nap;
import me.ichun.mods.dogslie.Pose;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(WolfRenderState.class)
public class WolfRenderStateMixin implements Nap.NapState {
    @Unique
    private Pose dogslie$pose;

    @Override
    public void dogslie$setPose(Pose pose) { dogslie$pose = pose; }

    @Override
    public Pose dogslie$pose() { return dogslie$pose; }
}
