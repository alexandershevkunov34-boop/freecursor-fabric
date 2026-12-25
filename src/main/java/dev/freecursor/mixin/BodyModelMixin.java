package dev.freecursor.mixin;

import dev.freecursor.Body;
import net.minecraft.util.Arm;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class BodyModelMixin {
    @Inject(method = "setModelPose", at = @At("TAIL"))
    private void freecursor$hide(AbstractClientPlayerEntity player, CallbackInfo ci) {
        if (!Body.rendering) return;
        PlayerEntityModel<AbstractClientPlayerEntity> model = ((PlayerEntityRenderer) (Object) this).getModel();
        model.head.visible = model.hat.visible = false;
        model.leftArm.visible = model.leftSleeve.visible = Body.offArm && Body.offSide == Arm.LEFT;
        model.rightArm.visible = model.rightSleeve.visible = Body.offArm && Body.offSide == Arm.RIGHT;
    }
}
