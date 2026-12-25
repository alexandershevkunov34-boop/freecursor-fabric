package dev.freecursor.mixin;

import dev.freecursor.Body;
import dev.freecursor.FreeCursor;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// руки модели (их видят другие и вы по F5) повторяют то, что вы держите перед камерой
@Mixin(PlayerEntityModel.class)
public class ArmsPoseMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void freecursor$hold(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        // своё тело от 1-го лица не трогаем; лук и щит позирует сама игра
        if (Body.rendering || entity.isUsingItem() || entity.isSleeping() || entity.isFallFlying()
                || entity.isInSwimmingPose() || entity.getMainHandStack().isEmpty()) return;
        PlayerEntityModel<?> model = (PlayerEntityModel<?>) (Object) this;
        boolean right = entity.getMainArm() == Arm.RIGHT;
        var main = right ? model.rightArm : model.leftArm;
        var off = right ? model.leftArm : model.rightArm;
        float side = right ? 1 : -1;
        float headPitch = model.head.pitch, headYaw = model.head.yaw;

        if (FreeCursor.isGun(entity.getMainHandStack())) {
            // ствол смотрит туда же, куда прицел; вторая рука поддерживает цевьё
            main.pitch = -MathHelper.HALF_PI + headPitch;
            main.yaw = headYaw - 0.1f * side;
            off.pitch = -MathHelper.HALF_PI + headPitch + 0.12f;
            off.yaw = headYaw + 0.6f * side;
            main.roll = off.roll = 0;
        } else {
            // предмет приподнят и тянется за взглядом, взмах при ударе остаётся
            main.pitch = main.pitch * 0.5f - 0.7f + headPitch * 0.6f;
            main.yaw += headYaw * 0.6f;
        }
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftSleeve.copyTransform(model.leftArm);
    }
}
