package dev.freecursor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FreeCursorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.freecursor.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.freecursor"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.wasPressed()) {
                FreeCursor.enabled = !FreeCursor.enabled;
                FreeCursor.center();
                if (mc.player != null) mc.player.sendMessage(
                        Text.translatable(FreeCursor.enabled ? "freecursor.on" : "freecursor.off"), true);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(Steps::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(Body::render);
        ClientTickEvents.END_CLIENT_TICK.register(Turning::tick);
        ClientPlayConnectionEvents.JOIN.register((h, s, mc) -> FreeCursor.center());
        WorldRenderEvents.LAST.register(ctx ->
                FreeCursor.frame(ctx.projectionMatrix(), ctx.positionMatrix()));
        HudRenderCallback.EVENT.register((ctx, counter) -> drawCursor(ctx));
    }

    private static void drawCursor(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!FreeCursor.active() || mc.options.hudHidden || mc.currentScreen != null) return;
        int cx = (int) (FreeCursor.x * ctx.getScaledWindowWidth());
        int cy = (int) (FreeCursor.y * ctx.getScaledWindowHeight());

        if (Config.SHOW_HINT) drawHint(ctx, mc);

        float alpha = FreeCursor.cursorAlpha;
        if (alpha < 0.04f) return;
        alpha *= 1 - 0.5f * FreeCursor.middleBlend; // зажато колесико: полупрозрачная
        int shadow = (int) (0xB0 * alpha) << 24;
        drawDot(ctx, mc, FreeCursor.x, FreeCursor.y, alpha, FreeCursor.enemyBlend);

        float cooldown = mc.player.getAttackCooldownProgress(0);
        if (cooldown < 1) {
            ctx.fill(cx - 8, cy + 11, cx + 8, cy + 13, shadow);
            ctx.fill(cx - 8, cy + 11, cx - 8 + (int) (16 * cooldown), cy + 13, (int) (255 * alpha) << 24 | 0xFFFFFF);
        }
    }

    /** Гладкая точка, нарисованная в настоящих пикселях экрана, а не в крупных пикселях интерфейса. */
    private static void drawDot(DrawContext ctx, MinecraftClient mc, double x, double y, float alpha, float enemy) {
        float gui = (float) mc.getWindow().getScaleFactor();
        float radius = Math.max(3f, 1.4f * gui);
        float outline = Math.max(1f, 0.35f * gui);
        // белый -> приглушённый красно-серый
        int r = (int) MathHelper.lerp(enemy, 255f, 205f);
        int g = (int) MathHelper.lerp(enemy, 255f, 105f);
        int b = (int) MathHelper.lerp(enemy, 255f, 105f);

        ctx.getMatrices().push();
        ctx.getMatrices().scale(1 / gui, 1 / gui, 1);
        float cx = (float) (x * ctx.getScaledWindowWidth() * gui);
        float cy = (float) (y * ctx.getScaledWindowHeight() * gui);
        int reach = (int) Math.ceil(radius + outline) + 1;
        for (int py = (int) cy - reach; py <= (int) cy + reach; py++) {
            for (int px = (int) cx - reach; px <= (int) cx + reach; px++) {
                float d = (float) Math.hypot(px + 0.5f - cx, py + 0.5f - cy);
                // сглаженный край: сначала тонкий тёмный контур, потом сама точка
                float ring = MathHelper.clamp(radius + outline + 0.5f - d, 0, 1);
                float core = MathHelper.clamp(radius + 0.5f - d, 0, 1);
                if (ring > core) ctx.fill(px, py, px + 1, py + 1, (int) (110 * alpha * (ring - core)) << 24);
                if (core > 0) ctx.fill(px, py, px + 1, py + 1, (int) (255 * alpha * core) << 24 | r << 16 | g << 8 | b);
            }
        }
        ctx.getMatrices().pop();
    }

    /** Полупрозрачная подсказка в правом нижнем углу. */
    private static void drawHint(DrawContext ctx, MinecraftClient mc) {
        Text[] lines = new Text[4];
        int textWidth = 0;
        for (int i = 0; i < lines.length; i++) {
            lines[i] = Text.translatable("freecursor.hint." + (i + 1));
            textWidth = Math.max(textWidth, mc.textRenderer.getWidth(lines[i]));
        }
        float scale = 0.75f;
        int w = 34 + textWidth + 6, h = 54;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(ctx.getScaledWindowWidth() - 4, ctx.getScaledWindowHeight() - 4, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.getMatrices().translate(-w, -h, 0);
        ctx.fill(0, 0, w, h, 0x70000000);

        // значок мыши с подсвеченным колесиком
        ctx.fill(11, 5, 23, 23, 0xA0FFFFFF);
        ctx.fill(12, 6, 22, 22, 0xC0202020);
        ctx.fill(17, 6, 18, 14, 0xA0FFFFFF);
        ctx.fill(12, 13, 22, 14, 0xA0FFFFFF);
        ctx.fill(16, 8, 19, 13, 0xFFFFD040);

        // стрелки вокруг курсора: край экрана = направление поворота
        ctx.drawCenteredTextWithShadow(mc.textRenderer, "▲", 17, 27, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, "◀ + ▶", 17, 35, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, "▼", 17, 43, 0xFFFFFF);

        int[] rows = {5, 15, 31, 41};
        for (int i = 0; i < lines.length; i++) {
            ctx.drawTextWithShadow(mc.textRenderer, lines[i], 34, rows[i], i < 2 ? 0xFFE080 : 0xE0E0E0);
        }
        ctx.getMatrices().pop();
    }
}
