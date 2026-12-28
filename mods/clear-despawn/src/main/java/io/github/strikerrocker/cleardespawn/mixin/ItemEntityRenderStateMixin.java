package io.github.strikerrocker.cleardespawn.mixin;

import io.github.strikerrocker.cleardespawn.HiddenItemState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements HiddenItemState {
    @Unique
    private boolean cleardespawn$hidden;

    @Override
    public void cleardespawn$setHidden(boolean hidden) {
        cleardespawn$hidden = hidden;
    }

    @Override
    public boolean cleardespawn$isHidden() {
        return cleardespawn$hidden;
    }
}
