package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Render.class)
public class MixinRenderShadowCull {

    @Inject(method = "doRenderShadowAndFire", at = @At("HEAD"), cancellable = true)
    private void hypercore$cullDistantShadows(
        Entity entityIn, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci
    ) {
        if (!HyperCoreConfig.rendering.enableRenderCulling || entityIn == null) return;
        Entity view = Minecraft.getMinecraft().getRenderViewEntity();
        if (view == null || view == entityIn) return;
        double maxDist = HyperCoreConfig.rendering.shadowRenderDistance;
        if (entityIn.getDistanceSq(view) > maxDist * maxDist) {
            PerfStats.incCulledRender();
            ci.cancel();
        }
    }
}
