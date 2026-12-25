package dev.freecursor;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Своё тело от первого лица: без головы и рук (руки рисуются перед камерой как обычно). */
public final class Body {
    public static boolean rendering;

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (!Config.SHOW_BODY || p == null || ctx.camera().isThirdPerson() || mc.getCameraEntity() != p
                || p.isSpectator() || p.isInvisible() || p.isSleeping() || p.isFallFlying()
                || p.isInSwimmingPose() || p.isUsingRiptide()
                || ctx.matrixStack() == null || ctx.consumers() == null) return;

        float td = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        double back = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevBodyYaw, p.bodyYaw));
        double x = MathHelper.lerp(td, p.lastRenderX, p.getX()) - cam.x + Math.sin(back) * Config.BODY_BACK;
        double y = MathHelper.lerp(td, p.lastRenderY, p.getY()) - cam.y;
        double z = MathHelper.lerp(td, p.lastRenderZ, p.getZ()) - cam.z - Math.cos(back) * Config.BODY_BACK;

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
