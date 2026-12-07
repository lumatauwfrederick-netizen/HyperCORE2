package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public class MixinEntityItemMerge {

    @Inject(method = "searchForOtherItemsNearby", at = @At("HEAD"), cancellable = true)
    private void hypercore$throttleItemMergeSearch(CallbackInfo ci) {
        if (!HyperCoreConfig.entityCulling.enableFastItemMerging) {
            return;
        }
        EntityItem self = (EntityItem) (Object) this;
        if ((self.ticksExisted & 3) != 0 && PerfStats.isTpsUnderPressure()) {
            ci.cancel();
        }
    }
}
