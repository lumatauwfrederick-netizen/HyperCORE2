package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Chunk.class)
public class MixinChunkLightCache {

    @Shadow @Final private ExtendedBlockStorage[] storageArrays;

    @Inject(method = "getLightFor", at = @At("HEAD"), cancellable = true)
    private void hypercore$fastGetLightFor(EnumSkyBlock type, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (!HyperCoreConfig.lighting.enableLightSectionCache) return;
        int y = pos.getY();
        if (y < 0 || (y >> 4) >= this.storageArrays.length) {
            cir.setReturnValue(type.defaultLightValue);
            return;
        }
        if (this.storageArrays[y >> 4] == Chunk.NULL_BLOCK_STORAGE) {
            cir.setReturnValue(type.defaultLightValue);
        }
    }
}
