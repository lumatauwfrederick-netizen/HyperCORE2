package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MixinMinecraftFpsBoost {

    @Inject(method = "getLimitFramerate", at = @At("HEAD"), cancellable = true)
    private void hypercore$unfocusedFpsSaver(CallbackInfoReturnable<Integer> cir) {
        if (!HyperCoreConfig.rendering.enableBackgroundFpsSaver) {
            return;
        }
        if (!Display.isActive()) {
            cir.setReturnValue(HyperCoreConfig.rendering.unfocusedFpsCap);
        }
    }
}
