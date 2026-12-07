package net.hypercore.client;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PerfHudOverlay {

    private long lastSampleMs = 0L;
    private int lastCulledTicks = 0;
    private int lastCulledAi = 0;
    private int lastPathSkips = 0;
    private int lastCollisionSkips = 0;
    private int lastCulledRenders = 0;
    private int lastLightSkips = 0;

    @SubscribeEvent
    public void onRenderText(RenderGameOverlayEvent.Text event) {
        if (!HyperCoreConfig.hud.showPerfOverlay) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;

        long now = System.currentTimeMillis();
        if (now - lastSampleMs >= 1000L) {
            lastSampleMs = now;
            lastCulledTicks = PerfStats.getAndResetCulledEntityTicks();
            lastCulledAi = PerfStats.getAndResetCulledAiTicks();
            lastPathSkips = PerfStats.getAndResetCachedPathSkips();
            lastCollisionSkips = PerfStats.getAndResetCulledCollisions();
            lastCulledRenders = PerfStats.getAndResetCulledRenders();
            lastLightSkips = PerfStats.getAndResetLightSkips();
        }

        long maxMemMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L);
        long usedMemMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024L * 1024L);
        String tpsTag = PerfStats.isTpsUnderPressure() ? "§e[TPS Guard]§r " : "";

        event.getLeft().add(String.format(
            "§bHyperCore Ultra v8.5.6§r %s| %d FPS | %.1f mspt | RAM: %d/%d MB",
            tpsTag, Minecraft.getDebugFPS(), PerfStats.getSmoothedMspt(), usedMemMb, maxMemMb
        ));
        event.getLeft().add(String.format(
            "§7Saved/s:§r Ent=%d AI=%d Path=%d Coll=%d Light=%d Render=%d | Dedup=%d",
            lastCulledTicks, lastCulledAi, lastPathSkips, lastCollisionSkips,
            lastLightSkips, lastCulledRenders, PerfStats.getDeduplicatedQuads()
        ));
    }
}
