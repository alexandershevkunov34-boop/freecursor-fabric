package dev.freecursor;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Своё тело от первого лица: без головы и рук (руки рисуются перед камерой как обычно). */
public final class Body {
    public static boolean rendering;
    /**
     * Руки всегда одни — те, что перед камерой. У тела дорисовывается только вторая рука,
     * когда перед камерой её нет, чтобы плечо не выглядело обрубком.
     */
    public static boolean offArm;
    public static Arm offSide = Arm.LEFT;

    private static boolean needsOffArm(ClientPlayerEntity p) {
        ItemStack main = p.getMainHandStack();
        // эти предметы и так показывают обе руки перед камерой
        return !FreeCursor.isGun(main) && !p.isUsingItem()
                && !main.isOf(Items.FILLED_MAP) && !main.isOf(Items.CROSSBOW);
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
        offArm = needsOffArm(p);
        offSide = p.getMainArm().getOpposite();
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
