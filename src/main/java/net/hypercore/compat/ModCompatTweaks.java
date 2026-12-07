package net.hypercore.compat;

import net.hypercore.HyperCoreMod;
import net.hypercore.config.HyperCoreConfig;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.common.Loader;

public final class ModCompatTweaks {

    public static boolean hasTinkers, hasGalacticraft, hasCyclic, hasFurniture;
    public static boolean hasThermal, hasAe2, hasEnderIo, hasTwilight, hasBop, hasMekanism, hasBotania, hasJei;

    private ModCompatTweaks() {}

    public static void detectLoadedMods() {
        hasTinkers = Loader.isModLoaded("tconstruct");
        hasGalacticraft = Loader.isModLoaded("galacticraftcore");
        hasCyclic = Loader.isModLoaded("cyclicmagic");
        hasFurniture = Loader.isModLoaded("cfm");
        hasThermal = Loader.isModLoaded("thermalexpansion");
        hasAe2 = Loader.isModLoaded("appliedenergistics2");
        hasEnderIo = Loader.isModLoaded("enderio");
        hasTwilight = Loader.isModLoaded("twilightforest");
        hasBop = Loader.isModLoaded("biomesoplenty");
        hasMekanism = Loader.isModLoaded("mekanism");
        hasBotania = Loader.isModLoaded("botania");
        hasJei = Loader.isModLoaded("jei");

        HyperCoreMod.LOGGER.info(
            "HyperCore ModCompat: TConstruct={}, GC={}, Cyclic={}, CFM={}, Thermal={}, AE2={}, EnderIO={}, Twilight={}, BoP={}, Mekanism={}, Botania={}, JEI={}",
            hasTinkers, hasGalacticraft, hasCyclic, hasFurniture, hasThermal, hasAe2, hasEnderIo, hasTwilight, hasBop, hasMekanism, hasBotania, hasJei
        );
    }

    public static boolean isProtectedSpaceEntity(Entity entity) {
        if (!HyperCoreConfig.modCompat.enableModCompatTweaks || !HyperCoreConfig.modCompat.protectGalacticraftEntities || entity == null || !hasGalacticraft) {
            return false;
        }
        return entity.getClass().getName().contains("micdoodle8.mods.galacticraft");
    }

    public static boolean isAggressiveTileEntityCullTarget(TileEntity te) {
        if (!HyperCoreConfig.modCompat.enableModCompatTweaks || te == null) return false;
        String name = te.getClass().getName();
        if (hasFurniture && HyperCoreConfig.modCompat.cullFurnitureTileEntities && name.contains("com.mrcrayfish.furniture")) return true;
        if (hasTinkers && HyperCoreConfig.modCompat.optimizeTinkersSmeltery && name.contains("slimeknights.tconstruct")) return true;
        if (hasCyclic && HyperCoreConfig.modCompat.throttleCyclicParticles && name.contains("com.lothrazar.cyclicmagic")) return true;
        if (hasMekanism && name.contains("mekanism.common.tile")) return true;
        if (hasBotania && name.contains("vazkii.botania.common.block.tile")) return true;
        return false;
    }
}
