package net.hypercore.ai;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

public class AdaptiveMobBrainHandler {

    private static final String TAG_INITIALIZED = "hypercore_iq_init";

    @SubscribeEvent
    public void onMobSpawn(EntityJoinWorldEvent event) {
        if (!HyperCoreConfig.mobAi.enableDailyAdaptiveLearning || event.getWorld().isRemote) {
            return;
        }
        if (!(event.getEntity() instanceof EntityMob)) {
            return;
        }
        EntityMob mob = (EntityMob) event.getEntity();
        NBTTagCompound data = mob.getEntityData();
        if (data.getBoolean(TAG_INITIALIZED)) {
            return;
        }
        data.setBoolean(TAG_INITIALIZED, true);

        long day = Math.max(0L, event.getWorld().getWorldTime() / 24000L);
        if (day == 0L) {
            return;
        }

        double followBonus = Math.min(HyperCoreConfig.mobAi.maxDailyFollowRangeBonus, day * 0.5);
        IAttributeInstance followAttr = mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
        if (followAttr != null && followAttr.getBaseValue() < 16.0 + followBonus) {
            followAttr.setBaseValue(16.0 + followBonus);
        }

        double speedBonus = Math.min(0.06, day * 0.0015);
        IAttributeInstance speedAttr = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (speedAttr != null && speedAttr.getBaseValue() < 0.32) {
            speedAttr.setBaseValue(speedAttr.getBaseValue() + speedBonus);
        }

        double kbResist = Math.min(0.45, day * 0.01);
        IAttributeInstance kbAttr = mob.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null && kbAttr.getBaseValue() < kbResist) {
            kbAttr.setBaseValue(kbResist);
        }

        double dmgBonus = Math.min(4.0, day * 0.1);
        IAttributeInstance dmgAttr = mob.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        if (dmgAttr != null && dmgAttr.getBaseValue() < 12.0) {
            dmgAttr.setBaseValue(dmgAttr.getBaseValue() + dmgBonus);
        }

        if (HyperCoreConfig.mobAi.enableTacticalCombatAi && day >= 5) {
            Random rng = mob.getRNG();
            double gearChance = Math.min(0.55, day * 0.012);

            if (mob.getItemStackFromSlot(EntityEquipmentSlot.OFFHAND).isEmpty() && day >= 10 && rng.nextDouble() < gearChance) {
                mob.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            }
            if (mob.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND).isEmpty() && rng.nextDouble() < gearChance) {
                mob.setItemStackToSlot(
                    EntityEquipmentSlot.MAINHAND,
                    new ItemStack(day >= 25 ? Items.IRON_PICKAXE : Items.IRON_SWORD)
                );
            }
            if (mob.getItemStackFromSlot(EntityEquipmentSlot.CHEST).isEmpty() && rng.nextDouble() < gearChance * 0.7) {
                mob.setItemStackToSlot(
                    EntityEquipmentSlot.CHEST,
                    new ItemStack(day >= 30 ? Items.DIAMOND_CHESTPLATE : Items.IRON_CHESTPLATE)
                );
            }
            if (mob.getItemStackFromSlot(EntityEquipmentSlot.HEAD).isEmpty() && rng.nextDouble() < gearChance * 0.7) {
                mob.setItemStackToSlot(
                    EntityEquipmentSlot.HEAD,
                    new ItemStack(day >= 30 ? Items.DIAMOND_HELMET : Items.IRON_HELMET)
                );
            }
        }
    }
}
