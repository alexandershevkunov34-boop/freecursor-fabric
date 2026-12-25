package dev.freecursor.mixin;

import dev.freecursor.Body;
import net.minecraft.util.Arm;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
public class BodyArmorMixin {
    // шлем и наручи не должны висеть перед камерой
    @Inject(method = "setVisible", at = @At("TAIL"))
    private void freecursor$hide(BipedEntityModel<?> model, EquipmentSlot slot, CallbackInfo ci) {
        if (!Body.rendering) return;
        model.head.visible = model.hat.visible = false;
        model.leftArm.visible &= Body.offArm && Body.offSide == Arm.LEFT;
        model.rightArm.visible &= Body.offArm && Body.offSide == Arm.RIGHT;
    }
}
