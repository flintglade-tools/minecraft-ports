package me.ichun.mods.dogslie.mixin;

import me.ichun.mods.dogslie.LyingModel;
import me.ichun.mods.dogslie.Pose;
import net.minecraft.client.model.animal.wolf.BabyWolfModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BabyWolfModel.class)
public abstract class BabyWolfModelMixin extends WolfModel implements LyingModel {
    private BabyWolfModelMixin(ModelPart root) { super(root); }

    @Override
    public void dogslie$lie(Pose pose) {
        pose.apply(true, head, null, rightFrontLeg, leftFrontLeg, tail, body, rightHindLeg, leftHindLeg, 0);
    }
}
