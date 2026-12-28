package me.ichun.mods.dogslie.mixin;

import me.ichun.mods.dogslie.LyingModel;
import me.ichun.mods.dogslie.Nap;
import me.ichun.mods.dogslie.Pose;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WolfModel.class)
public class WolfModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/WolfRenderState;)V", at = @At("TAIL"))
    private void dogslie$lieDown(WolfRenderState state, CallbackInfo ci) {
        Pose pose = ((Nap.NapState) state).dogslie$pose();
        if (pose != null && this instanceof LyingModel model) model.dogslie$lie(pose);
    }
}
