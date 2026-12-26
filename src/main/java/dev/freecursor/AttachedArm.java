package dev.freecursor;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Рука перед камерой, растущая из плеча своего тела: от плеча до того места, где держится предмет. */
public final class AttachedArm {
    /** Проекция мира с прошлого кадра: нужна, чтобы плечо совпало с телом на экране. */
    public static float worldScaleX = 1, worldScaleY = 1.43f;

    public static boolean applies(AbstractClientPlayerEntity p, ItemStack item) {
        return Body.visible() && !FreeCursor.isGun(p.getMainHandStack()) && !p.isUsingItem()
                && !item.isOf(Items.FILLED_MAP) && !item.isOf(Items.CROSSBOW);
    }

    public static void render(AbstractClientPlayerEntity p, float td, Arm arm, ItemStack item, float swing,
            float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerEntityRenderer renderer)) return;
        float side = arm == Arm.RIGHT ? 1 : -1;

        // точка хвата в системе координат руки, с тем же взмахом, что у предмета
        float root = MathHelper.sqrt(swing);
        Vector3f grip = item.isEmpty()
                ? new Vector3f(side * 0.46f, -0.44f, -0.82f)
                : new Vector3f(side * 0.56f, -0.62f, -0.72f);
        grip.add(-side * 0.3f * MathHelper.sin(root * MathHelper.PI),
                0.18f * MathHelper.sin(root * MathHelper.TAU) - 0.6f * equip,
                -0.22f * MathHelper.sin(swing * MathHelper.PI));
        matrices.peek().getPositionMatrix().transformPosition(grip);

        // плечо тела: из мира в пространство камеры, затем поправка на другой угол обзора руки
        Camera camera = mc.gameRenderer.getCamera();
        double yaw = Math.toRadians(MathHelper.lerpAngleDegrees(td, p.prevBodyYaw, p.bodyYaw));
        Vec3d shoulderWorld = Body.position(p, td).add(
                -Math.cos(yaw) * side * 0.31, p.isSneaking() ? 1.12 : 1.36, -Math.sin(yaw) * side * 0.31);
        Vector3f shoulder = shoulderWorld.subtract(camera.getPos()).toVector3f();
        new Quaternionf(camera.getRotation()).conjugate().transform(shoulder);
        float handY = (float) (1 / Math.tan(Math.toRadians(35)));
        float handX = handY * mc.getWindow().getFramebufferHeight() / mc.getWindow().getFramebufferWidth();
        shoulder.x *= worldScaleX / handX;
        shoulder.y *= worldScaleY / handY;
        new Matrix4f(RenderSystem.getModelViewMatrix()).invert().transformPosition(shoulder);

        Vector3f dir = new Vector3f(grip).sub(shoulder);
        float length = dir.length();
        if (length < 0.05f) return;
        dir.div(length);

        PlayerEntityModel<AbstractClientPlayerEntity> model = renderer.getModel();
        boolean right = arm == Arm.RIGHT;
        VertexConsumer buffer = consumers.getBuffer(
                RenderLayer.getEntityTranslucent(p.getSkinTextures().texture()));

        matrices.push();
        matrices.loadIdentity();
        matrices.translate(shoulder.x, shoulder.y, shoulder.z);
        matrices.multiply(new Quaternionf().rotationTo(0, 1, 0, dir.x, dir.y, dir.z));
        matrices.scale(1, length / 0.75f, 1);
        matrices.translate(side / 16f, 2 / 16f, 0);
        draw(right ? model.rightArm : model.leftArm, matrices, buffer, light);
        if (p.isPartVisible(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE)) {
            draw(right ? model.rightSleeve : model.leftSleeve, matrices, buffer, light);
        }
        matrices.pop();
    }

    private static void draw(ModelPart part, MatrixStack matrices, VertexConsumer buffer, int light) {
        ModelTransform old = part.getTransform();
        boolean visible = part.visible;
        part.setTransform(ModelTransform.NONE);
        part.visible = true;
        part.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
        part.setTransform(old);
        part.visible = visible;
    }

    private AttachedArm() {}
}
