package net.hypercore.config;

import net.hypercore.HyperCoreMod;
import net.minecraftforge.common.config.Config;

@Config(modid = HyperCoreMod.MODID, name = "hypercore")
public class HyperCoreConfig {

    public static final TpsStability tpsStability = new TpsStability();
    public static final EntityCulling entityCulling = new EntityCulling();
    public static final MobAi mobAi = new MobAi();
    public static final Trading trading = new Trading();
    public static final WorldLoot worldLoot = new WorldLoot();
    public static final LightingAndWorldGen lighting = new LightingAndWorldGen();
    public static final FarmingAndHarvest farming = new FarmingAndHarvest();
    public static final ChunkRendering chunkRendering = new ChunkRendering();
    public static final Rendering rendering = new Rendering();
    public static final Memory memory = new Memory();
    public static final ModCompat modCompat = new ModCompat();
    public static final Hud hud = new Hud();

    public static class TpsStability {
        public boolean enableAdaptiveTpsGuard = true;
        @Config.RangeDouble(min = 20.0, max = 49.0) public double tpsPressureThresholdMs = 38.0;
        public boolean enableSmoothChunkUnloads = true;
    }

    public static class EntityCulling {
        public boolean enableEntityActivationRange = true;
        @Config.RangeInt(min = 12, max = 128) public int monsterActivationRange = 32;
        @Config.RangeInt(min = 12, max = 128) public int animalActivationRange = 28;
        @Config.RangeInt(min = 8, max = 96) public int miscActivationRange = 16;
        @Config.RangeInt(min = 2, max = 20) public int inactiveTickInterval = 4;

        @Config.Comment("Throttle dense dropped EntityItem piles to prevent mob-farm TPS drops.")
        public boolean enableFastItemMerging = true;
    }

    public static class MobAi {
        public boolean enableAiThrottling = true;
        public boolean enablePathfindingCache = true;
        @Config.RangeInt(min = 2, max = 40) public int pathfindingCooldownTicks = 10;
        @Config.RangeInt(min = 16, max = 96) public int distantAiRange = 32;
        public boolean enableCollisionCap = true;
        @Config.RangeInt(min = 2, max = 32) public int maxCollisionsPerEntity = 8;
        public boolean throttleIdleLookHelper = true;
        @Config.Comment("Hostile mobs scale IQ (follow range, tactical speed, knockback resist, damage) as world days pass.")
        public boolean enableDailyAdaptiveLearning = true;
        @Config.RangeInt(min = 0, max = 32) public int maxDailyFollowRangeBonus = 16;

        @Config.Comment("Enable hostile mob tactical combat: equipping armor/tools/shields, dodging, and block-breaking.")
        public boolean enableTacticalCombatAi = true;

        @Config.Comment("Allow high-IQ hostile mobs to break soft obstructing blocks when chasing a target.")
        public boolean enableMobBlockBreaking = true;

        @Config.Comment("Allow high-IQ hostile mobs to sidestep-dodge or block incoming attacks with shields.")
        public boolean enableMobDodgeAndShield = true;
    }

    public static class Trading {
        public boolean enableBetterVillagerTrades = true;
        @Config.RangeInt(min = 7, max = 64) public int refreshedMaxTradeUses = 24;
    }

    public static class WorldLoot {
        @Config.Comment("Inject upgraded bonus loot pools into vanilla dungeons, temples, strongholds, nether bridges, and end cities.")
        public boolean enableEnhancedStructureLoot = true;
    }

    public static class LightingAndWorldGen {
        public boolean enableLightSectionCache = true;
        public boolean enableWorldGenLightGuard = true;
    }

    public static class FarmingAndHarvest {
        public boolean enableRightClickHarvest = true;
        public boolean preventFarmlandTrample = true;
        public boolean enableFastLeafDecay = true;
    }

    public static class ChunkRendering {
        public boolean enableChunkUploadPacing = true;
        @Config.RangeDouble(min = 1.0, max = 12.0) public double maxChunkUploadBudgetMs = 3.5;
    }

    public static class Rendering {
        public boolean lowEndPcMode = true;
        public boolean enableRenderCulling = true;
        @Config.RangeInt(min = 16, max = 192) public int tileEntityRenderDistance = 44;
        @Config.RangeInt(min = 16, max = 192) public int entityRenderDistance = 56;
        @Config.RangeInt(min = 8, max = 64) public int shadowRenderDistance = 20;
        public boolean enableParticleCap = true;
        @Config.RangeInt(min = 100, max = 4000) public int maxParticles = 600;
        public boolean smartTextureAnimations = true;
        public boolean fastMath = true;
        public boolean optimizeAdvancementGui = true;

        @Config.Comment("Cap FPS when Minecraft window is unfocused/minimized to save CPU/GPU on low-end PCs.")
        public boolean enableBackgroundFpsSaver = true;

        @Config.RangeInt(min = 5, max = 60)
        public int unfocusedFpsCap = 15;
    }

    public static class Memory {
        public boolean deduplicateBakedQuads = true;
        public boolean aggressiveRamReduction = true;
    }

    public static class ModCompat {
        public boolean enableModCompatTweaks = true;
        public boolean cullFurnitureTileEntities = true;
        public boolean optimizeTinkersSmeltery = true;
        public boolean protectGalacticraftEntities = true;
        public boolean throttleCyclicParticles = true;
    }

    public static class Hud {
        public boolean showPerfOverlay = true;
    }
}
