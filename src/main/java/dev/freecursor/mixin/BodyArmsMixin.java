package dev.freecursor.mixin;

import dev.freecursor.Body;
import dev.freecursor.FreeCursor;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// руки своего тела держат предмет перед собой, а не висят по швам
@Mixin(PlayerEntityModel.class)
public class BodyArmsMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void freecursor$hold(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        if (!Body.rendering || !Body.arms || entity.isUsingItem()) return;
        PlayerEntityModel<?> model = (PlayerEntityModel<?>) (Object) this;
        boolean right = entity.getMainArm() == Arm.RIGHT;
        var main = right ? model.rightArm : model.leftArm;
        var off = right ? model.leftArm : model.rightArm;
        float side = right ? 1 : -1;

        if (FreeCursor.isGun(entity.getMainHandStack())) {
            // двуручный хват: правая у приклада, левая тянется к цевью
            main.pitch = -1.3f;
            main.yaw = -0.15f * side;
            off.pitch = -1.25f;
            off.yaw = 0.7f * side;
            main.roll = off.roll = 0;
        } else {
            // взмах при ударе остаётся: добавляем подъём к ванильной позе
            main.pitch = main.pitch * 0.5f - (entity.getMainHandStack().isEmpty() ? 0.35f : 0.85f);
            if (!entity.getOffHandStack().isEmpty()) off.pitch = off.pitch * 0.5f - 0.85f;
        }
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftSleeve.copyTransform(model.leftArm);
    }
}
