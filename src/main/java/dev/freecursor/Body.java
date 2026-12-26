package dev.freecursor;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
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
        return p.getOffHandStack().isEmpty() && !FreeCursor.isGun(main) && !p.isUsingItem()
                && !main.isOf(Items.FILLED_MAP) && !main.isOf(Items.CROSSBOW);
    }

    /** Рисуется ли сейчас своё тело от первого лица. */
    public static boolean visible() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        return Config.SHOW_BODY && p != null && mc.getCameraEntity() == p
                && mc.options.getPerspective().isFirstPerson()
                && !p.isSpectator() && !p.isInvisible() && !p.isSleeping() && !p.isFallFlying()
                && !p.isInSwimmingPose() && !p.isUsingRiptide();
    }

    /** Где стоит своё тело: чуть позади игрока, чтобы не лезло в камеру. */
    public static Vec3d position(AbstractClientPlayerEntity p, float td) {
        float shift = Config.BODY_BACK + 0.12f * MathHelper.clamp((p.getPitch(td) - 40) / 40, 0, 1);
        double back = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevBodyYaw, p.bodyYaw));
        return new Vec3d(
                MathHelper.lerp(td, p.lastRenderX, p.getX()) + Math.sin(back) * shift,
                MathHelper.lerp(td, p.lastRenderY, p.getY()),
                MathHelper.lerp(td, p.lastRenderZ, p.getZ()) - Math.cos(back) * shift);
    }

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (!visible() || ctx.matrixStack() == null || ctx.consumers() == null) return;

        float td = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        offArm = needsOffArm(p);
        offSide = p.getMainArm().getOpposite();
        Vec3d pos = position(p, td).subtract(cam);

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MatrixStack matrices = ctx.matrixStack();
        rendering = true;
        try {
            dispatcher.render(p, pos.x, pos.y, pos.z, p.getYaw(td), td, matrices, ctx.consumers(),
                    dispatcher.getLight(p, td));
        } finally {
            rendering = false;
        }
    }

    private Body() {}
}
