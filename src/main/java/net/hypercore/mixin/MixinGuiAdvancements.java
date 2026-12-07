package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.client.gui.advancements.GuiScreenAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiScreenAdvancements.class)
public class MixinGuiAdvancements {

    @Redirect(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/advancements/GuiScreenAdvancements;drawDefaultBackground()V"
        )
    )
    private void hypercore$fastAdvancementBackground(GuiScreenAdvancements gui) {
        if (!HyperCoreConfig.rendering.optimizeAdvancementGui) {
            gui.drawDefaultBackground();
        }
    }
}
