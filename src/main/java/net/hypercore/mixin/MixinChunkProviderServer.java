package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.world.gen.ChunkProviderServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ChunkProviderServer.class)
public class MixinChunkProviderServer {

    @ModifyConstant(method = "tick", constant = @Constant(intValue = 100))
    private int hypercore$smoothChunkUnloadBatch(int originalLimit) {
        return HyperCoreConfig.tpsStability.enableSmoothChunkUnloads ? 24 : originalLimit;
    }
}
