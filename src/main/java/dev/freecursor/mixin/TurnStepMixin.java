package dev.freecursor.mixin;

import dev.freecursor.Turning;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ступни остаются на месте при развороте и переставляются по очереди
@Mixin(PlayerEntityModel.class)
public class TurnStepMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void freecursor$step(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        PlayerEntityModel<?> model = (PlayerEntityModel<?>) (Object) this;
        // модель общая для всех игроков, поэтому бёдра сначала возвращаем на место
        model.rightLeg.pivotX = -1.9f;
        model.leftLeg.pivotX = 1.9f;

        Turning.State s = Turning.get(entity);
        if (s != null) {
            float td = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
            float body = MathHelper.lerpAngleDegrees(td, entity.prevBodyYaw, entity.bodyYaw);
            freecursor$leg(model.rightLeg, s, 0, -1.9f, body, td);
            freecursor$leg(model.leftLeg, s, 1, 1.9f, body, td);
        }
        model.rightPants.copyTransform(model.rightLeg);
        model.leftPants.copyTransform(model.leftLeg);
    }

    private static void freecursor$leg(ModelPart leg, Turning.State s, int i, float hip, float body, float td) {
        float foot = MathHelper.lerpAngleDegrees(td, s.prevFoot[i], s.foot[i]);
        float angle = MathHelper.clamp(MathHelper.wrapDegrees(foot - body), -75, 75)
                * MathHelper.RADIANS_PER_DEGREE;
        float lift = MathHelper.lerp(td, s.prevLift[i], s.lift[i]);
        leg.yaw += angle;
        // бедро поворачивается вокруг центра тела, чтобы ступня не скользила
        leg.pivotX = hip * MathHelper.cos(angle);
        leg.pivotZ -= hip * MathHelper.sin(angle);
        // подъём ноги во время перестановки
        leg.pivotY -= lift * 2.6f;
        leg.pitch -= lift * 0.38f;
    }
}
