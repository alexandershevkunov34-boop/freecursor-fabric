package dev.freecursor.mixin;

import dev.freecursor.FreeCursor;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// картинка в оптике рисуется отдельной камерой: поворачиваем её туда, куда наведён ствол
@Pseudo
@Mixin(targets = "com.vicmatskiv.pointblank.client.render.AuxLevelRenderer", remap = false)
public class PbScopeMixin {
    @Inject(method = "renderToTarget", at = @At("HEAD"), remap = false)
    private void freecursor$begin(RenderTickCounter counter, float partial, CallbackInfo ci) {
        FreeCursor.beginScope();
    }

    @Inject(method = "renderToTarget", at = @At("RETURN"), remap = false)
    private void freecursor$end(RenderTickCounter counter, float partial, CallbackInfo ci) {
        FreeCursor.endScope();
    }
}
