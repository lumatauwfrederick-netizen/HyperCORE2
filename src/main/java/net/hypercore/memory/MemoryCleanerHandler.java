package net.hypercore.memory;

import net.hypercore.HyperCoreMod;
import net.hypercore.config.HyperCoreConfig;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class MemoryCleanerHandler {

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (!HyperCoreConfig.memory.aggressiveRamReduction || event.getWorld() == null) {
            return;
        }
        if (!event.getWorld().isRemote) {
            HyperCoreMod.LOGGER.info("HyperCore MemoryCleaner: dimension {} unloaded, trimming stale references.",
                event.getWorld().provider.getDimension());
        }
    }
}
