package me.ichun.mods.dogslie.mixin;

import me.ichun.mods.dogslie.LyingModel;
import me.ichun.mods.dogslie.Pose;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AdultWolfModel.class)
public abstract class AdultWolfModelMixin extends WolfModel implements LyingModel {
    @Shadow
    @Final
    private ModelPart upperBody;

    private AdultWolfModelMixin(ModelPart root) { super(root); }

    @Override
    public void dogslie$lie(Pose pose) {
        pose.apply(false, head, upperBody, rightFrontLeg, leftFrontLeg, tail, body, rightHindLeg, leftHindLeg, 1);
    }
}
