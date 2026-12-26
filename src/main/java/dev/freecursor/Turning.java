package dev.freecursor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Корпус идёт за головой, а ступни стоят на месте. Когда корпус отвернулся слишком далеко,
 * ноги по очереди переставляются в новое положение.
 */
public final class Turning {
    /** Индекс 0 — правая нога, 1 — левая. */
    public static final class State {
        float body;
        public final float[] foot = new float[2], prevFoot = new float[2];
        public final float[] lift = new float[2], prevLift = new float[2];
        int stepping = -1;
        float progress, from;
    }

    private static final Map<AbstractClientPlayerEntity, State> STATES = new WeakHashMap<>();

    public static State get(Object entity) {
        return STATES.get(entity);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.isPaused()) return;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p.hasVehicle() || p.isSleeping() || p.isFallFlying() || p.isInSwimmingPose()) {
                STATES.remove(p);
                continue;
            }
            update(p, p == mc.player ? p.getYaw() : p.headYaw);
        }
    }

    private static void update(AbstractClientPlayerEntity p, float look) {
        State s = STATES.get(p);
        if (s == null) {
            s = new State();
            s.body = s.foot[0] = s.foot[1] = look;
            STATES.put(p, s);
        }
        float oldBody = s.body;
        float diff = MathHelper.wrapDegrees(look - oldBody);
        float turn = diff * 0.6f;
        if (Math.abs(diff - turn) > 25) turn = diff - Math.signum(diff) * 25;
        s.body = oldBody + turn;

        for (int i = 0; i < 2; i++) {
            s.prevFoot[i] = s.foot[i];
            s.prevLift[i] = s.lift[i];
            s.lift[i] = 0;
        }

        boolean standing = p.isOnGround() && p.getVelocity().horizontalLengthSquared() < 0.002;
        if (!standing) {
            // на ходу и в прыжке ноги просто догоняют корпус, шагает обычная анимация
            s.stepping = -1;
            for (int i = 0; i < 2; i++) s.foot[i] += MathHelper.wrapDegrees(s.body - s.foot[i]) * 0.45f;
        } else {
            if (s.stepping < 0) {
                float right = MathHelper.wrapDegrees(s.body - s.foot[0]);
                float left = MathHelper.wrapDegrees(s.body - s.foot[1]);
                // первой идёт та нога, в сторону которой поворачиваемся
                int first = Math.abs(right - left) > 4
                        ? (Math.abs(right) > Math.abs(left) ? 0 : 1)
                        : (right > 0 ? 0 : 1);
                float off = first == 0 ? right : left;
                float other = first == 0 ? left : right;
                if (Math.abs(off) > 32 || (Math.abs(off) > 10 && Math.abs(other) < 6)) {
                    s.stepping = first;
                    s.progress = 0;
                    s.from = s.foot[first];
                }
            }
            if (s.stepping >= 0) {
                int i = s.stepping;
                float behind = Math.abs(MathHelper.wrapDegrees(s.body - s.from));
                // чем сильнее разворот, тем быстрее шаг
                s.progress = Math.min(1, s.progress + (behind > 60 ? 0.34f : 0.22f));
                float ease = s.progress * s.progress * (3 - 2 * s.progress);
                s.foot[i] = s.from + MathHelper.wrapDegrees(s.body - s.from) * ease;
                s.lift[i] = MathHelper.sin(s.progress * MathHelper.PI);
                if (s.progress >= 1) s.stepping = -1;
            }
        }
        // ноги не могут перекрутиться относительно корпуса
        for (int i = 0; i < 2; i++) {
            float off = MathHelper.wrapDegrees(s.body - s.foot[i]);
            if (Math.abs(off) > 75) s.foot[i] = s.body - Math.signum(off) * 75;
        }

        p.prevBodyYaw = oldBody;
        p.bodyYaw = s.body;
    }

    private Turning() {}
}
