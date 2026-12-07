package net.hypercore.farming;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FarmingAndHarvestHandler {

    @SubscribeEvent
    public void onRightClickCrop(PlayerInteractEvent.RightClickBlock event) {
        if (!HyperCoreConfig.farming.enableRightClickHarvest || event.getHand() != EnumHand.MAIN_HAND) return;
        World world = event.getWorld();
        if (world.isRemote) return;

        BlockPos pos = event.getPos();
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        EntityPlayer player = event.getEntityPlayer();

        if (block instanceof BlockCrops && ((BlockCrops) block).isMaxAge(state)) {
            harvestAndReplant(world, pos, state, block.getDefaultState(), player, false);
            event.setCanceled(true);
        } else if (block instanceof BlockNetherWart && state.getValue(BlockNetherWart.AGE) >= 3) {
            harvestAndReplant(world, pos, state, block.getDefaultState(), player, true);
            event.setCanceled(true);
        }
    }

    private static void harvestAndReplant(
        World world, BlockPos pos, IBlockState matureState, IBlockState replantState, EntityPlayer player, boolean isNetherWart
    ) {
        NonNullList<ItemStack> drops = NonNullList.create();
        matureState.getBlock().getDrops(drops, world, pos, matureState, 0);

        boolean consumedSeed = false;
        for (ItemStack stack : drops) {
            if (stack.isEmpty()) continue;
            if (!consumedSeed && (isNetherWart ? stack.getItem() == Items.NETHER_WART : isSeedItem(stack))) {
                stack.shrink(1);
                consumedSeed = true;
            }
            if (!stack.isEmpty()) {
                Block.spawnAsEntity(world, pos, stack);
            }
        }
        world.setBlockState(pos, replantState, 3);
        player.swingArm(EnumHand.MAIN_HAND);
    }

    private static boolean isSeedItem(ItemStack stack) {
        return stack.getItem() == Items.WHEAT_SEEDS
            || stack.getItem() == Items.BEETROOT_SEEDS
            || stack.getItem() == Items.CARROT
            || stack.getItem() == Items.POTATO;
    }

    @SubscribeEvent
    public void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (HyperCoreConfig.farming.preventFarmlandTrample) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBlockBreakFastLeaves(BlockEvent.BreakEvent event) {
        if (!HyperCoreConfig.farming.enableFastLeafDecay || event.getWorld().isRemote) return;
        World world = event.getWorld();
        BlockPos origin = event.getPos();
        for (EnumFacing facing : EnumFacing.VALUES) {
            BlockPos neighbor = origin.offset(facing);
            IBlockState state = world.getBlockState(neighbor);
            if (state.getBlock() instanceof BlockLeaves) {
                world.scheduleUpdate(neighbor, state.getBlock(), 4);
            }
        }
    }
}
