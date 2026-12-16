package dev.neonafterimage.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class AfterimageStore {
    private static final ArrayDeque<Snapshot> HISTORY = new ArrayDeque<>();

    private static final ThreadLocal<Boolean> RENDERING_GHOST =
            ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Integer> GHOST_ALPHA =
            ThreadLocal.withInitial(() -> 255);
    private static final ThreadLocal<Integer> GHOST_TINT =
            ThreadLocal.withInitial(() -> 0xFFFFFFFF);

    private static Snapshot current;
    private static long lastCaptureTime = 0L;

    private AfterimageStore() {}

    public record Snapshot(EntityRenderState state, double x, double y, double z, long timestampMs) {}

    public static void capture(EntityRenderState state, double x, double y, double z) {
        long now = System.currentTimeMillis();
        long lifetime = AfterimageConfig.lifetimeMs;
        long interval = AfterimageConfig.captureIntervalMs;
        int maxStates = AfterimageConfig.maxStates;

        current = new Snapshot(state, x, y, z, now);

        while (!HISTORY.isEmpty() && (now - HISTORY.peekFirst().timestampMs()) > lifetime) {
            HISTORY.removeFirst();
        }

        if (now - lastCaptureTime >= interval) {
            HISTORY.addLast(current);
            lastCaptureTime = now;
            while (HISTORY.size() > maxStates) {
                HISTORY.removeFirst();
            }
        }
    }

    public static Snapshot current() {
        return current;
    }

    public static List<Snapshot> previousSnapshots() {
        long now = System.currentTimeMillis();
        long lifetime = AfterimageConfig.lifetimeMs;
        while (!HISTORY.isEmpty() && (now - HISTORY.peekFirst().timestampMs()) > lifetime) {
            HISTORY.removeFirst();
        }

        if (HISTORY.isEmpty()) return List.of();
        List<Snapshot> result = new ArrayList<>(HISTORY);
        if (!result.isEmpty() && current != null && result.get(result.size() - 1) == current) {
            result.remove(result.size() - 1);
        }
        return result;
    }

    public static void clear() {
        HISTORY.clear();
        current = null;
        lastCaptureTime = 0L;
    }

    public static boolean isRenderingGhost() {
        return RENDERING_GHOST.get();
    }

    public static int ghostAlpha() {
        return GHOST_ALPHA.get();
    }

    public static int ghostTint() {
        return GHOST_TINT.get();
    }

    public static void beginGhost(int alpha, int tint) {
        RENDERING_GHOST.set(true);
        GHOST_ALPHA.set(alpha);
        GHOST_TINT.set(tint);
    }

    public static void endGhost() {
        RENDERING_GHOST.set(false);
        GHOST_ALPHA.set(255);
        GHOST_TINT.set(0xFFFFFFFF);
    }
}
