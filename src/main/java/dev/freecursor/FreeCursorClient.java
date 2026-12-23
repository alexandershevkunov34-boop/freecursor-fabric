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

        // чёрная обводка, затем белое перекрестие
        ctx.fill(cx - 5, cy - 1, cx + 6, cy + 2, 0x90000000);
        ctx.fill(cx - 1, cy - 5, cx + 2, cy + 6, 0x90000000);
        ctx.fill(cx - 4, cy, cx + 5, cy + 1, 0xFFFFFFFF);
        ctx.fill(cx, cy - 4, cx + 1, cy + 5, 0xFFFFFFFF);

        float cooldown = mc.player.getAttackCooldownProgress(0);
        if (cooldown < 1) {
            ctx.fill(cx - 8, cy + 8, cx + 8, cy + 10, 0x90000000);
            ctx.fill(cx - 8, cy + 8, cx - 8 + (int) (16 * cooldown), cy + 10, 0xFFFFFFFF);
        }
    }
}
