package dev.freecursor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Покачивание камеры и рук в такт шагам и «присед» при приземлении. */
public final class Steps {
    private static float dip, prevDip, sprint, prevSprint;
    private static double fallSpeed;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.isPaused()) return;
        prevDip = dip;
        prevSprint = sprint;
        sprint += ((p.isSprinting() ? 1f : 0f) - sprint) * 0.25f;
        dip *= 0.72f;
        if (!p.isOnGround()) {
            fallSpeed = Math.min(0, p.getVelocity().y);
        } else {
            if (fallSpeed < -0.3 && !p.isTouchingWater()) {
                dip = (float) Math.min(0.28, -fallSpeed * 0.22);
            }
            fallSpeed = 0;
        }
    }

    public static void apply(ClientPlayerEntity p, MatrixStack matrices, float td) {
        float step = p.horizontalSpeed - p.prevHorizontalSpeed;
        float phase = -(p.horizontalSpeed + step * td) * MathHelper.PI;
        float amount = MathHelper.lerp(td, p.prevStrideDistance, p.strideDistance) * Config.STEP_STRENGTH;
        float run = 1 + 0.45f * MathHelper.lerp(td, prevSprint, sprint);
        float side = MathHelper.sin(phase);
        // резкий низ шага и плавный верх: чувствуется удар ступни
        float lift = (float) Math.pow(Math.abs(MathHelper.cos(phase)), 0.65);
        float land = MathHelper.lerp(td, prevDip, dip);

        matrices.translate(side * amount * 0.55f * run, -lift * amount * 0.9f * run + land, 0);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * amount * 5f * run));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.cos(phase) * amount * 1.4f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
                Math.abs(MathHelper.cos(phase - 0.3f)) * amount * 5.5f * run + land * 9f));
    }

    private Steps() {}
}
