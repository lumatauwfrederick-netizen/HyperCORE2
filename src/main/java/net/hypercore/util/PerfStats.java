package net.hypercore.util;

import net.hypercore.config.HyperCoreConfig;

import java.util.concurrent.atomic.AtomicInteger;

public final class PerfStats {

    private static final AtomicInteger culledEntityTicks = new AtomicInteger(0);
    private static final AtomicInteger culledAiTicks = new AtomicInteger(0);
    private static final AtomicInteger cachedPathSkips = new AtomicInteger(0);
    private static final AtomicInteger culledCollisions = new AtomicInteger(0);
    private static final AtomicInteger culledRenders = new AtomicInteger(0);
    private static final AtomicInteger lightSkips = new AtomicInteger(0);
    private static final AtomicInteger deduplicatedQuads = new AtomicInteger(0);

    private static volatile double smoothedMspt = 0.0;

    private PerfStats() {}

    public static void incCulledEntityTick() { culledEntityTicks.incrementAndGet(); }
    public static void incCulledAiTick() { culledAiTicks.incrementAndGet(); }
    public static void incCachedPathSkip() { cachedPathSkips.incrementAndGet(); }
    public static void incCulledCollision() { culledCollisions.incrementAndGet(); }
    public static void incCulledRender() { culledRenders.incrementAndGet(); }
    public static void incLightSkip() { lightSkips.incrementAndGet(); }
    public static void addDeduplicatedQuads(int count) { deduplicatedQuads.addAndGet(count); }

    public static void recordServerTickNs(long ns) {
        double ms = ns / 1_000_000.0;
        smoothedMspt = smoothedMspt == 0.0 ? ms : (smoothedMspt * 0.85 + ms * 0.15);
    }

    public static double getSmoothedMspt() { return smoothedMspt; }

    public static boolean isTpsUnderPressure() {
        return HyperCoreConfig.tpsStability.enableAdaptiveTpsGuard
            && smoothedMspt > HyperCoreConfig.tpsStability.tpsPressureThresholdMs;
    }

    public static int getAndResetCulledEntityTicks() { return culledEntityTicks.getAndSet(0); }
    public static int getAndResetCulledAiTicks() { return culledAiTicks.getAndSet(0); }
    public static int getAndResetCachedPathSkips() { return cachedPathSkips.getAndSet(0); }
    public static int getAndResetCulledCollisions() { return culledCollisions.getAndSet(0); }
    public static int getAndResetCulledRenders() { return culledRenders.getAndSet(0); }
    public static int getAndResetLightSkips() { return lightSkips.getAndSet(0); }
    public static int getDeduplicatedQuads() { return deduplicatedQuads.get(); }
}
