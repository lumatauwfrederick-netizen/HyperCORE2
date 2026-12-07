package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChunkRenderDispatcher.class)
public class MixinChunkRenderDispatcher {

    @ModifyVariable(method = "runChunkUploads", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private long hypercore$paceChunkUploadBudget(long finishTimeNano) {
        if (!HyperCoreConfig.chunkRendering.enableChunkUploadPacing) return finishTimeNano;
        long budgetNs = (long) (HyperCoreConfig.chunkRendering.maxChunkUploadBudgetMs * 1_000_000.0);
        return Math.min(finishTimeNano, System.nanoTime() + budgetNs);
    }
}
