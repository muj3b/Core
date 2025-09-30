package org.defaultmod.runtime;

import org.defaultmod.config.DefaultConfig;

public final class ServerAdaptiveTuner {
    private static volatile long lastTickNs = 0L;
    private static volatile double extraDrop = 0.0; // additional server particle drop
    private static volatile long lastLogNs = 0L;

    private ServerAdaptiveTuner() {}

    public static void onServerTick() {
    if (!DefaultConfig.Server.Adaptive.enabled) return;
        long now = System.nanoTime();
        long prev = lastTickNs;
        lastTickNs = now;
        if (prev == 0L) return;
        double dt = (now - prev) / 1_000_000_000.0;
        if (dt <= 0) return;
        double tps = 1.0 / dt;
        // server TPS history is used client-side only when in singleplayer; still fine to record
        try {
            org.defaultmod.runtime.PerfHistory.pushTps(tps);
        } catch (Throwable ignored) {}
    double err = DefaultConfig.Server.Adaptive.targetTps - tps; // positive if below target
    double norm = err / Math.max(1.0, DefaultConfig.Server.Adaptive.targetTps);
    double range = Math.max(0.0, DefaultConfig.Server.Adaptive.maxExtraDrop - DefaultConfig.Server.Adaptive.minExtraDrop);
    double delta = DefaultConfig.Server.Adaptive.response * norm * range;
    double next = clamp(extraDrop + delta, DefaultConfig.Server.Adaptive.minExtraDrop, DefaultConfig.Server.Adaptive.maxExtraDrop);
        double alpha = 0.25;
        extraDrop = alpha * next + (1 - alpha) * extraDrop;

    if (DefaultConfig.Metrics.enabled) {
            if (lastLogNs == 0L) lastLogNs = now;
        if ((now - lastLogNs) / 1_000_000_000.0 >= DefaultConfig.Metrics.serverLogSeconds) {
                lastLogNs = now;
                long bursts = org.defaultmod.runtime.Metrics.serverParticleBurstsDropped.getAndSet(0);
                long scaled = org.defaultmod.runtime.Metrics.serverParticlesScaled.getAndSet(0);
                long mergeSkips = org.defaultmod.runtime.Metrics.serverItemMergeSkips.getAndSet(0);
                System.out.printf("[DefaultMod] Server TPS=%.2f extraDrop=%.2f droppedBursts=%d scaled=%d mergeSkips=%d\n", tps, getExtraDrop(), bursts, scaled, mergeSkips);
            }
        }
    }

    public static double getExtraDrop() {
    return DefaultConfig.Server.Adaptive.enabled ? clamp(extraDrop, DefaultConfig.Server.Adaptive.minExtraDrop, DefaultConfig.Server.Adaptive.maxExtraDrop) : 0.0;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
