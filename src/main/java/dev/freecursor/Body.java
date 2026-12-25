package dev.freecursor;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Своё тело от первого лица: без головы и рук (руки рисуются перед камерой как обычно). */
public final class Body {
    public static boolean rendering;
    /** Показывать ли руки у тела: только когда обычная рука перед камерой уже ушла из кадра. */
    public static boolean arms;

    /** 0 — рука перед камерой на месте, 1 — полностью убрана (смотрим на ноги). */
    public static float handDown(AbstractClientPlayerEntity p, float pitch) {
        if (!Config.SHOW_BODY || p.isUsingItem()
                || p.getMainHandStack().isOf(Items.FILLED_MAP) || p.getOffHandStack().isOf(Items.FILLED_MAP)) {
            return 0;
        }
        float down = MathHelper.clamp((pitch - 35) / 22, 0, 1);
        // в прицеле оружие остаётся перед камерой
        return FreeCursor.isGun(p.getMainHandStack()) ? down * (1 - FreeCursor.adsAmount()) : down;
    }

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (!Config.SHOW_BODY || p == null || ctx.camera().isThirdPerson() || mc.getCameraEntity() != p
                || p.isSpectator() || p.isInvisible() || p.isSleeping() || p.isFallFlying()
                || p.isInSwimmingPose() || p.isUsingRiptide()
                || ctx.matrixStack() == null || ctx.consumers() == null) return;

        float td = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        float down = handDown(p, p.getPitch(td));
        arms = down > 0.35f;
        // чем ниже смотрим, тем дальше отодвигаем тело: не видно «среза» на шее
        float shift = Config.BODY_BACK + 0.12f * MathHelper.clamp((p.getPitch(td) - 40) / 40, 0, 1);
        double back = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevBodyYaw, p.bodyYaw));
        double x = MathHelper.lerp(td, p.lastRenderX, p.getX()) - cam.x + Math.sin(back) * shift;
        double y = MathHelper.lerp(td, p.lastRenderY, p.getY()) - cam.y;
        double z = MathHelper.lerp(td, p.lastRenderZ, p.getZ()) - cam.z - Math.cos(back) * shift;

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MatrixStack matrices = ctx.matrixStack();
        rendering = true;
        try {
            dispatcher.render(p, x, y, z, p.getYaw(td), td, matrices, ctx.consumers(),
                    dispatcher.getLight(p, td));
        } finally {
            rendering = false;
        }
    }

    private Body() {}
}
