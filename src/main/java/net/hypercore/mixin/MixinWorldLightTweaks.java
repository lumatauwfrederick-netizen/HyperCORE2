package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class MixinWorldLightTweaks {

    @Shadow public abstract boolean isAreaLoaded(BlockPos center, int radius, boolean allowEmpty);

    @Inject(method = "checkLightFor", at = @At("HEAD"), cancellable = true)
    private void hypercore$guardCascadingLightUpdates(
        EnumSkyBlock lightType, BlockPos pos, CallbackInfoReturnable<Boolean> cir
    ) {
        if (!HyperCoreConfig.lighting.enableWorldGenLightGuard) return;
        if (!this.isAreaLoaded(pos, 17, false)) {
            PerfStats.incLightSkip();
            cir.setReturnValue(false);
        }
    }
}
