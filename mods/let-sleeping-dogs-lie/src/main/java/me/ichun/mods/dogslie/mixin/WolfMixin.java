package me.ichun.mods.dogslie.mixin;

import me.ichun.mods.dogslie.Nap;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Wolf.class)
public abstract class WolfMixin implements Nap.Napper {
    @Unique
    private final Nap dogslie$nap = new Nap();

    @Shadow
    private WolfSoundVariant.WolfSoundSet getSoundSet() { throw new AssertionError(); }

    @Inject(method = "tick", at = @At("TAIL"))
    private void dogslie$tick(CallbackInfo ci) {
        Wolf dog = (Wolf) (Object) this;
        if (dog.level().isClientSide()) dogslie$nap.tick(dog, getSoundSet());
    }

    @Override
    public Nap dogslie$nap() { return dogslie$nap; }
}
