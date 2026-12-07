package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityLookHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLookHelper.class)
public class MixinEntityLookHelper {

    @Shadow @Final private EntityLiving entity;
    @Shadow private boolean isLooking;

    @Inject(method = "onUpdateLook", at = @At("HEAD"), cancellable = true)
    private void hypercore$throttleIdleLook(CallbackInfo ci) {
        if (!HyperCoreConfig.mobAi.throttleIdleLookHelper || this.isLooking) return;
        if (PerfStats.isTpsUnderPressure() && (this.entity.ticksExisted & 1) == 1) {
            ci.cancel();
        }
    }
}
