package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityCollisionCap {

    @Inject(method = "collideWithEntity", at = @At("HEAD"), cancellable = true)
    private void hypercore$capEntityCollisions(Entity other, CallbackInfo ci) {
        if (!HyperCoreConfig.mobAi.enableCollisionCap || other == null) {
            return;
        }
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        List<Entity> nearby = self.world.getEntitiesInAABBexcluding(
            self, self.getEntityBoundingBox(), e -> e != null && e.canBePushed()
        );
        if (nearby.size() > HyperCoreConfig.mobAi.maxCollisionsPerEntity
            && ((self.ticksExisted + other.getEntityId()) & 1) == 1) {
            PerfStats.incCulledCollision();
            ci.cancel();
        }
    }
}
