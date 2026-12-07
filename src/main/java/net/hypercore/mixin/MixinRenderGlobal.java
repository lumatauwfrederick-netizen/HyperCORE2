package net.hypercore.mixin;

import net.hypercore.compat.ModCompatTweaks;
import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderGlobal.class)
public class MixinRenderGlobal {

    @Redirect(
        method = "renderEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ICamera;DDD)Z"
        )
    )
    private boolean hypercore$cullDistantEntity(
        RenderManager manager, Entity entity, ICamera camera, double camX, double camY, double camZ
    ) {
        if (!manager.shouldRender(entity, camera, camX, camY, camZ)) return false;
        if (!HyperCoreConfig.rendering.enableRenderCulling) return true;
        if (entity instanceof EntityPlayer || entity instanceof EntityDragon || entity instanceof EntityWither || ModCompatTweaks.isProtectedSpaceEntity(entity)) {
            return true;
        }

        double maxDist = HyperCoreConfig.rendering.lowEndPcMode
            ? Math.min(48.0, HyperCoreConfig.rendering.entityRenderDistance)
            : HyperCoreConfig.rendering.entityRenderDistance;
        double dx = entity.posX - camX;
        double dy = entity.posY - camY;
        double dz = entity.posZ - camZ;
        if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
            PerfStats.incCulledRender();
            return false;
        }
        return true;
    }

    @Redirect(
        method = "renderEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/tileentity/TileEntityRendererDispatcher;render(Lnet/minecraft/tileentity/TileEntity;FI)V"
        )
    )
    private void hypercore$cullDistantTileEntity(
        TileEntityRendererDispatcher dispatcher, TileEntity te, float partialTicks, int destroyStage
    ) {
        if (HyperCoreConfig.rendering.enableRenderCulling && te != null) {
            Entity view = Minecraft.getMinecraft().getRenderViewEntity();
            if (view != null) {
                double maxDist = HyperCoreConfig.rendering.tileEntityRenderDistance;
                if (ModCompatTweaks.isAggressiveTileEntityCullTarget(te)) {
                    maxDist = Math.min(maxDist, 32.0);
                }
                if (te.getDistanceSq(view.posX, view.posY, view.posZ) > maxDist * maxDist && !te.isGlobalRenderer()) {
                    PerfStats.incCulledRender();
                    return;
                }
            }
        }
        dispatcher.render(te, partialTicks, destroyStage);
    }
}
