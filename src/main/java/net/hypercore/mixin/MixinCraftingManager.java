package net.hypercore.mixin;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CraftingManager.class)
public class MixinCraftingManager {

    @Unique private static IRecipe hypercore$lastMatchedRecipe = null;

    @Inject(method = "findMatchingRecipe", at = @At("HEAD"), cancellable = true)
    private static void hypercore$fastRecipeLookup(
        InventoryCrafting craftMatrix, World worldIn, CallbackInfoReturnable<IRecipe> cir
    ) {
        if (hypercore$lastMatchedRecipe != null
            && worldIn != null
            && hypercore$lastMatchedRecipe.matches(craftMatrix, worldIn)) {
            cir.setReturnValue(hypercore$lastMatchedRecipe);
        }
    }

    @Inject(method = "findMatchingRecipe", at = @At("RETURN"))
    private static void hypercore$cacheMatchedRecipe(
        InventoryCrafting craftMatrix, World worldIn, CallbackInfoReturnable<IRecipe> cir
    ) {
        IRecipe result = cir.getReturnValue();
        if (result != null) {
            hypercore$lastMatchedRecipe = result;
        }
    }
}
