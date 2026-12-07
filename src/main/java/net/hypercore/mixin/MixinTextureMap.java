package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(TextureMap.class)
public class MixinTextureMap {

    @Shadow @Final private List<TextureAtlasSprite> listAnimatedSprites;
    @Unique private int hypercore$animFrame = 0;

    @Inject(method = "updateAnimations", at = @At("HEAD"), cancellable = true)
    private void hypercore$throttleAnimations(CallbackInfo ci) {
        if (!HyperCoreConfig.rendering.smartTextureAnimations) return;
        hypercore$animFrame++;
        if (this.listAnimatedSprites.size() > 64 && (hypercore$animFrame & 1) == 1) {
            ci.cancel();
        }
    }
}
