package dev.freecursor.mixin;

import dev.freecursor.FreeCursor;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionManagerMixin {
    @Inject(method = "interactItem", at = @At("HEAD"))
    private void freecursor$aim(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        FreeCursor.beginAim();
    }

    @Inject(method = "interactItem", at = @At("RETURN"))
    private void freecursor$restore(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        FreeCursor.endAim();
    }
}
