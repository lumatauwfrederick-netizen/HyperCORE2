package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.entity.ai.EntityAITasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAITasks.class)
public class MixinEntityAITasks {

    @Unique private int hypercore$aiTickCounter = 0;

    @Inject(method = "onUpdateTasks", at = @At("HEAD"), cancellable = true)
    private void hypercore$throttleAiTasks(CallbackInfo ci) {
        if (!HyperCoreConfig.mobAi.enableAiThrottling) return;
        hypercore$aiTickCounter++;
        if (PerfStats.isTpsUnderPressure() && (hypercore$aiTickCounter & 1) == 1) {
            PerfStats.incCulledAiTick();
            ci.cancel();
        }
    }
}
