package net.hypercore.mixin;

import net.hypercore.compat.ModCompatTweaks;
import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(World.class)
public abstract class MixinWorldEntityCulling {

    @Shadow @Final public List<EntityPlayer> playerEntities;
    @Shadow public abstract void updateEntity(Entity ent);

    @Redirect(
        method = "updateEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;updateEntity(Lnet/minecraft/entity/Entity;)V"
        )
    )
    private void hypercore$redirectUpdateEntity(World world, Entity entity) {
        if (!HyperCoreConfig.entityCulling.enableEntityActivationRange
            || world.isRemote
            || shouldAlwaysTick(entity)
            || ModCompatTweaks.isProtectedSpaceEntity(entity)) {
            this.updateEntity(entity);
            return;
        }

        boolean tpsPressure = PerfStats.isTpsUnderPressure();
        int range = getActivationRange(entity);
        if (tpsPressure) range = Math.max(10, (range * 3) / 4);
        double rangeSq = (double) range * (double) range;

        boolean active = false;
        for (int i = 0, size = this.playerEntities.size(); i < size; i++) {
            EntityPlayer player = this.playerEntities.get(i);
            double dx = player.posX - entity.posX;
            double dz = player.posZ - entity.posZ;
            if (dx * dx + dz * dz <= rangeSq) {
                active = true;
                break;
            }
        }

        if (active) {
            this.updateEntity(entity);
            return;
        }

        int interval = Math.max(2, HyperCoreConfig.entityCulling.inactiveTickInterval);
        if (tpsPressure) interval = Math.min(20, interval * 2);

        if (((entity.ticksExisted + entity.getEntityId()) % interval) == 0) {
            this.updateEntity(entity);
        } else {
            entity.ticksExisted++;
            PerfStats.incCulledEntityTick();
        }
    }

    private static boolean shouldAlwaysTick(Entity entity) {
        return entity instanceof EntityPlayer
            || entity instanceof EntityDragon
            || entity instanceof EntityWither
            || entity instanceof EntityThrowable
            || entity.isRiding()
            || entity.isBeingRidden()
            || entity.hurtResistantTime > 0
            || entity.forceSpawn;
    }

    private static int getActivationRange(Entity entity) {
        if (entity instanceof IMob) return HyperCoreConfig.entityCulling.monsterActivationRange;
        if (entity instanceof IAnimals) return HyperCoreConfig.entityCulling.animalActivationRange;
        if (entity instanceof EntityItem || entity instanceof EntityXPOrb) return HyperCoreConfig.entityCulling.miscActivationRange;
        return HyperCoreConfig.entityCulling.animalActivationRange;
    }
}
