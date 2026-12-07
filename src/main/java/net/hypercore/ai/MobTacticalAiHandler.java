package net.hypercore.ai;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class MobTacticalAiHandler {

    @SubscribeEvent
    public void onMobUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!HyperCoreConfig.mobAi.enableTacticalCombatAi || !HyperCoreConfig.mobAi.enableMobBlockBreaking) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityMob)) {
            return;
        }
        EntityMob mob = (EntityMob) event.getEntityLiving();
        World world = mob.world;
        if (world.isRemote || (mob.ticksExisted % 20) != 0) {
            return;
        }
        if (!world.getGameRules().getBoolean("mobGriefing")) {
            return;
        }
        EntityLivingBase target = mob.getAttackTarget();
        if (target == null || mob.getDistanceSq(target) > 144.0) {
            return;
        }
        long day = Math.max(0L, world.getWorldTime() / 24000L);
        if (day < 15) {
            return;
        }

        EnumFacing facing = mob.getHorizontalFacing();
        BlockPos frontPos = mob.getPosition().offset(facing).up();
        IBlockState state = world.getBlockState(frontPos);
        float hardness = state.getBlockHardness(world, frontPos);
        if (!state.getBlock().isAir(state, world, frontPos) && hardness >= 0.0f && hardness <= 2.5f) {
            world.destroyBlock(frontPos, true);
            mob.swingArm(mob.getActiveHand());
        }
    }

    @SubscribeEvent
    public void onMobAttacked(LivingAttackEvent event) {
        if (!HyperCoreConfig.mobAi.enableTacticalCombatAi || !HyperCoreConfig.mobAi.enableMobDodgeAndShield) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityMob)) {
            return;
        }
        EntityMob mob = (EntityMob) event.getEntityLiving();
        if (mob.world.isRemote) {
            return;
        }
        long day = Math.max(0L, mob.world.getWorldTime() / 24000L);
        if (day < 10) {
            return;
        }

        // Shield block check if holding an offhand shield
        if (mob.getHeldItemOffhand().getItem() == Items.SHIELD && mob.getRNG().nextDouble() < Math.min(0.40, day * 0.01)) {
            mob.world.playSound(null, mob.getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, mob.getSoundCategory(), 0.8f, 1.0f);
            event.setCanceled(true);
            return;
        }

        // Tactical sidestep dodge
        if (mob.onGround && mob.getRNG().nextDouble() < Math.min(0.28, day * 0.007)) {
            double dir = mob.getRNG().nextBoolean() ? 0.45 : -0.45;
            mob.motionX += dir;
            mob.motionZ += (mob.getRNG().nextBoolean() ? 0.25 : -0.25);
            mob.velocityChanged = true;
        }
    }
}
