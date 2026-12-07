package net.hypercore.trading;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class VillagerTradeHandler {

    @SubscribeEvent
    public void onInteractVillager(PlayerInteractEvent.EntityInteract event) {
        if (!HyperCoreConfig.trading.enableBetterVillagerTrades || event.getWorld().isRemote) {
            return;
        }
        if (!(event.getTarget() instanceof EntityVillager)) {
            return;
        }
        EntityVillager villager = (EntityVillager) event.getTarget();
        EntityPlayer player = event.getEntityPlayer();
        MerchantRecipeList recipes = villager.getRecipes(player);
        if (recipes == null || recipes.isEmpty()) {
            return;
        }

        int targetMax = HyperCoreConfig.trading.refreshedMaxTradeUses;
        for (int i = 0; i < recipes.size(); i++) {
            MerchantRecipe recipe = recipes.get(i);
            if (recipe != null && recipe.isRecipeDisabled()) {
                recipe.increaseMaxTradeUses(targetMax);
            }
        }
    }
}
