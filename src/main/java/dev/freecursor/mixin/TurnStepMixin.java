package dev.freecursor.mixin;

import dev.freecursor.Turning;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// переступание ногами, когда персонаж разворачивается на месте
@Mixin(PlayerEntityModel.class)
public class TurnStepMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void freecursor$step(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        Turning.State s = Turning.get(entity);
        if (s == null) return;
        float td = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
        float amount = MathHelper.lerp(td, s.prevAmount, s.amount);
        if (amount < 0.02f) return;
        float wave = MathHelper.sin(MathHelper.lerp(td, s.prevPhase, s.phase));
        float right = Math.max(0, wave) * amount;
        float left = Math.max(0, -wave) * amount;

        PlayerEntityModel<?> model = (PlayerEntityModel<?>) (Object) this;
        // по очереди: нога поднимается, выносится вперёд и доворачивается в сторону поворота
        model.rightLeg.pitch -= right * 0.45f;
        model.leftLeg.pitch -= left * 0.45f;
        model.rightLeg.pivotY -= right * 2.2f;
        model.leftLeg.pivotY -= left * 2.2f;
        model.rightLeg.yaw += right * 0.35f * s.direction;
        model.leftLeg.yaw += left * 0.35f * s.direction;
        model.rightPants.copyTransform(model.rightLeg);
        model.leftPants.copyTransform(model.leftLeg);
    }
}
