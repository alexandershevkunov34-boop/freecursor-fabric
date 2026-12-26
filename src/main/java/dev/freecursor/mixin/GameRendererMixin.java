package dev.freecursor.mixin;

import dev.freecursor.Config;
import dev.freecursor.FreeCursor;
import dev.freecursor.Steps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderHand", at = @At("HEAD"))
    private void freecursor$handsBegin(CallbackInfo ci) {
        FreeCursor.drawingHands = true;
    }

    @Inject(method = "renderHand", at = @At("RETURN"))
    private void freecursor$handsEnd(CallbackInfo ci) {
        FreeCursor.drawingHands = false;
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void freecursor$steps(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.STEP_BOB && mc.getCameraEntity() == mc.player && mc.player != null) {
            Steps.apply(mc.player, matrices, tickDelta);
            ci.cancel();
        }
    }

    @Inject(method = "updateCrosshairTarget", at = @At("TAIL"))
    private void freecursor$retarget(float tickDelta, CallbackInfo ci) {
        FreeCursor.retarget(tickDelta);
    }

    @ModifyArg(method = "renderHand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/GameRenderer;loadProjectionMatrix(Lorg/joml/Matrix4f;)V"))
    private Matrix4f freecursor$aimGun(Matrix4f projection) {
        return FreeCursor.aimGun(projection);
    }
}
