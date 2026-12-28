package me.ichun.mods.dogslie.mixin;

import me.ichun.mods.dogslie.Nap;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WolfRenderer.class)
public class WolfRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/wolf/Wolf;Lnet/minecraft/client/renderer/entity/state/WolfRenderState;F)V", at = @At("TAIL"))
    private void dogslie$pose(Wolf dog, WolfRenderState state, float partialTick, CallbackInfo ci) {
        ((Nap.NapState) state).dogslie$setPose(((Nap.Napper) dog).dogslie$nap().pose);
    }
}
