package net.hypercore.ai;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class MobSquadCoordinator {

    @SubscribeEvent
    public void onMobDamagedAlertSquad(LivingAttackEvent event) {
        if (!HyperCoreConfig.mobAi.enableTacticalCombatAi || event.getEntityLiving().world.isRemote) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityMob)) {
            return;
        }
        if (!(event.getSource().getTrueSource() instanceof EntityPlayer)) {
            return;
        }

        EntityMob wounded = (EntityMob) event.getEntityLiving();
        long day = Math.max(0L, wounded.world.getWorldTime() / 24000L);
        if (day < 12) {
            return;
        }

        EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
        AxisAlignedBB box = wounded.getEntityBoundingBox().grow(16.0, 6.0, 16.0);
        List<EntityMob> allies = wounded.world.getEntitiesWithinAABB(EntityMob.class, box);
        int alerted = 0;
        for (int i = 0; i < allies.size() && alerted < 4; i++) {
            EntityMob ally = allies.get(i);
            if (ally != wounded && ally.getAttackTarget() == null) {
                ally.setAttackTarget(attacker);
                alerted++;
            }
        }
    }
}
