package dev.freecursor.mixin;

import dev.freecursor.Config;
import dev.freecursor.FreeCursor;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// картинка в оптике рисуется отдельной камерой: поворачиваем её туда, куда наведён ствол
@Pseudo
@Mixin(targets = "com.vicmatskiv.pointblank.client.render.AuxLevelRenderer", remap = false)
public class PbScopeMixin {
    // мир для линзы рисуется второй раз, поэтому обновляем его не каждый кадр
    @Redirect(method = "renderToTarget", at = @At(value = "FIELD",
            target = "Lcom/vicmatskiv/pointblank/Config;pipScopeRefreshFrame:I", remap = false), remap = false)
    private int freecursor$refreshEvery() {
        // как и в самом Point Blank: 1 — каждый кадр, 3 — каждый третий
        return Config.SCOPE_REFRESH;
    }

    @Inject(method = "renderToTarget", at = @At("HEAD"), remap = false)
    private void freecursor$begin(RenderTickCounter counter, float partial, CallbackInfo ci) {
        FreeCursor.beginScope();
    }

    @Inject(method = "renderToTarget", at = @At("RETURN"), remap = false)
    private void freecursor$end(RenderTickCounter counter, float partial, CallbackInfo ci) {
        FreeCursor.endScope();
    }
}
