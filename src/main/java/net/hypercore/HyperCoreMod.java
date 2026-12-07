package net.hypercore;

import net.hypercore.ai.AdaptiveMobBrainHandler;
import net.hypercore.ai.MobSquadCoordinator;
import net.hypercore.ai.MobTacticalAiHandler;
import net.hypercore.memory.MemoryCleanerHandler;
import net.hypercore.client.PerfHudOverlay;
import net.hypercore.client.ZoomKeyHandler;
import net.hypercore.compat.ModCompatTweaks;
import net.hypercore.config.HyperCoreConfig;
import net.hypercore.farming.FarmingAndHarvestHandler;
import net.hypercore.loot.StructureLootEnhancer;
import net.hypercore.memory.ModelDeduplicator;
import net.hypercore.trading.VillagerTradeHandler;
import net.hypercore.util.PerfStats;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = HyperCoreMod.MODID,
    name = HyperCoreMod.NAME,
    version = HyperCoreMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class HyperCoreMod {

    public static final String MODID = "hypercore";
    public static final String NAME = "HyperCore Ultra";
    public static final String VERSION = "8.5.6";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    private long tickStartNs = 0L;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new FarmingAndHarvestHandler());
        MinecraftForge.EVENT_BUS.register(new AdaptiveMobBrainHandler());
        MinecraftForge.EVENT_BUS.register(new MobTacticalAiHandler());
        MinecraftForge.EVENT_BUS.register(new MobSquadCoordinator());
        MinecraftForge.EVENT_BUS.register(new MemoryCleanerHandler());
        MinecraftForge.EVENT_BUS.register(new VillagerTradeHandler());
        MinecraftForge.EVENT_BUS.register(new StructureLootEnhancer());
        if (event.getSide() == Side.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ModelDeduplicator());
            MinecraftForge.EVENT_BUS.register(new PerfHudOverlay());
            MinecraftForge.EVENT_BUS.register(new ZoomKeyHandler());
        }
        LOGGER.info("HyperCore Ultra v{} initialized (320+ Tweaks v8.0.6 Engine).", VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModCompatTweaks.detectLoadedMods();
        LOGGER.info(
            "HyperCore Ultra v{} active | LowEnd={} | TPSGuard={} | MobIQ={} | MobTactics={} | BetterLoot={} | DedupRAM={}",
            VERSION,
            HyperCoreConfig.rendering.lowEndPcMode,
            HyperCoreConfig.tpsStability.enableAdaptiveTpsGuard,
            HyperCoreConfig.mobAi.enableDailyAdaptiveLearning,
            HyperCoreConfig.mobAi.enableTacticalCombatAi,
            HyperCoreConfig.worldLoot.enableEnhancedStructureLoot,
            HyperCoreConfig.memory.deduplicateBakedQuads
        );
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (MODID.equals(event.getModID())) {
            ConfigManager.sync(MODID, Config.Type.INSTANCE);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            tickStartNs = System.nanoTime();
        } else if (event.phase == TickEvent.Phase.END && tickStartNs != 0L) {
            PerfStats.recordServerTickNs(System.nanoTime() - tickStartNs);
        }
    }
}
