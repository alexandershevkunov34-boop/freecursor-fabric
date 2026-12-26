package dev.freecursor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import java.util.Map;
import java.util.WeakHashMap;

/** Корпус всегда смотрит туда же, куда голова, а на месте разворачивается, переступая ногами. */
public final class Turning {
    public static final class State {
        float yaw;
        public float phase, prevPhase, amount, prevAmount, direction;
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
            // свой игрок смотрит по камере, чужие — по голове
            float look = p == mc.player ? p.getYaw() : p.headYaw;
            State s = STATES.get(p);
            if (s == null) {
                s = new State();
                s.yaw = look;
                STATES.put(p, s);
            }
            float old = s.yaw;
            float diff = MathHelper.wrapDegrees(look - old);
            float turn = MathHelper.clamp(diff * 0.4f, -22, 22);
            // корпус не отстаёт от головы дальше 40 градусов даже при резком развороте
            if (Math.abs(diff - turn) > 40) turn = diff - Math.signum(diff) * 40;
            s.yaw = old + turn;

            boolean standing = p.isOnGround() && p.getVelocity().horizontalLengthSquared() < 0.002;
            float target = standing ? MathHelper.clamp(Math.abs(turn) / 6f, 0, 1) : 0;
            s.prevPhase = s.phase;
            s.prevAmount = s.amount;
            s.amount += (target - s.amount) * 0.35f;
            if (s.amount > 0.03f) s.phase += 0.45f + Math.min(Math.abs(turn), 12) * 0.035f;
            if (Math.abs(turn) > 0.5f) s.direction = Math.signum(turn);

            p.prevBodyYaw = old;
            p.bodyYaw = s.yaw;
        }
    }

    private Turning() {}
}
