package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PathNavigate.class)
public abstract class MixinPathNavigate {

    @Shadow protected EntityLiving entity;
    @Shadow protected World world;

    @Unique private long hypercore$nextPathTick = 0L;
    @Unique private double hypercore$lastTargetX = Double.NaN;
    @Unique private double hypercore$lastTargetY = Double.NaN;
    @Unique private double hypercore$lastTargetZ = Double.NaN;

    @Inject(method = "tryMoveToXYZ", at = @At("HEAD"), cancellable = true)
    private void hypercore$cooldownMoveXYZ(double x, double y, double z, double speedIn, CallbackInfoReturnable<Boolean> cir) {
        if (!HyperCoreConfig.mobAi.enablePathfindingCache || this.world == null || this.entity == null) return;
        long now = this.world.getTotalWorldTime();
        boolean sameTarget = Math.abs(x - hypercore$lastTargetX) < 1.0
            && Math.abs(y - hypercore$lastTargetY) < 1.0
            && Math.abs(z - hypercore$lastTargetZ) < 1.0;

        if (sameTarget && now < hypercore$nextPathTick) {
            PerfStats.incCachedPathSkip();
            cir.setReturnValue(false);
            return;
        }
        hypercore$lastTargetX = x;
        hypercore$lastTargetY = y;
        hypercore$lastTargetZ = z;
        hypercore$nextPathTick = now + computeCooldownTicks();
    }

    @Inject(method = "tryMoveToEntityLiving", at = @At("HEAD"), cancellable = true)
    private void hypercore$cooldownMoveEntity(Entity target, double speedIn, CallbackInfoReturnable<Boolean> cir) {
        if (!HyperCoreConfig.mobAi.enablePathfindingCache || this.world == null || this.entity == null || target == null) return;
        if (this.entity.getDistanceSq(target) < 64.0) return;
        long now = this.world.getTotalWorldTime();
        if (now < hypercore$nextPathTick) {
            PerfStats.incCachedPathSkip();
            cir.setReturnValue(false);
            return;
        }
        hypercore$nextPathTick = now + computeCooldownTicks();
    }

    @Unique
    private int computeCooldownTicks() {
        int base = HyperCoreConfig.mobAi.pathfindingCooldownTicks;
        double distRangeSq = (double) HyperCoreConfig.mobAi.distantAiRange * HyperCoreConfig.mobAi.distantAiRange;
        boolean nearPlayer = false;
        for (int i = 0, size = this.world.playerEntities.size(); i < size; i++) {
            if (this.entity.getDistanceSq(this.world.playerEntities.get(i)) <= distRangeSq) {
                nearPlayer = true;
                break;
            }
        }
        int cooldown = nearPlayer ? Math.max(2, base / 2) : base;
        return PerfStats.isTpsUnderPressure() ? cooldown * 2 : cooldown;
    }
}
