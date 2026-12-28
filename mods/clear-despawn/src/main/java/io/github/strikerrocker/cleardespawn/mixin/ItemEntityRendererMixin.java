package io.github.strikerrocker.cleardespawn.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.strikerrocker.cleardespawn.ClearDespawn;
import io.github.strikerrocker.cleardespawn.Flash;
import io.github.strikerrocker.cleardespawn.HiddenItemState;
import io.github.strikerrocker.cleardespawn.ModConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void cleardespawn$decide(ItemEntity item, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
        ModConfig config = ClearDespawn.config;
        ((HiddenItemState) state).cleardespawn$setHidden(
                Flash.hidden(item.getAge(), config.despawnTime, config.flashStartTime, config.urgentFlash));
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void cleardespawn$skip(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (((HiddenItemState) state).cleardespawn$isHidden()) {
            ci.cancel();
        }
    }
}
