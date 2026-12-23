package dev.freecursor.mixin;

import dev.freecursor.FreeCursor;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Mouse.class)
public class MouseMixin {
    @Redirect(method = "updateMouse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
    private void freecursor$move(ClientPlayerEntity player, double dx, double dy) {
        if (!FreeCursor.active()) {
            player.changeLookDirection(dx, dy);
        } else if (FreeCursor.middleDown()) {
            FreeCursor.addMiddleTravel(dx, dy);
            player.changeLookDirection(dx, dy);
        } else {
            FreeCursor.moveCursor(dx, dy);
        }
    }
}
