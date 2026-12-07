package net.hypercore.memory;

import net.hypercore.HyperCoreMod;
import net.hypercore.config.HyperCoreConfig;
import net.hypercore.util.PerfStats;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class ModelDeduplicator {

    private static final EnumFacing[] FACINGS = {
        null, EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST
    };

    private static Field vertexDataField;
    private static Field domainField;
    private static Field pathField;

    static {
        for (String name : new String[]{"vertexData", "field_178215_a"}) {
            try { vertexDataField = BakedQuad.class.getDeclaredField(name); vertexDataField.setAccessible(true); break; } catch (NoSuchFieldException ignored) {}
        }
        for (String name : new String[]{"resourceDomain", "field_110626_a"}) {
            try { domainField = ResourceLocation.class.getDeclaredField(name); domainField.setAccessible(true); break; } catch (NoSuchFieldException ignored) {}
        }
        for (String name : new String[]{"resourcePath", "field_110625_b"}) {
            try { pathField = ResourceLocation.class.getDeclaredField(name); pathField.setAccessible(true); break; } catch (NoSuchFieldException ignored) {}
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onModelBake(ModelBakeEvent event) {
        if (!HyperCoreConfig.memory.deduplicateBakedQuads || vertexDataField == null) return;

        IRegistry<ModelResourceLocation, IBakedModel> registry = event.getModelRegistry();
        Map<IntArrayKey, int[]> vertexPool = new HashMap<>(8192);
        Map<String, String> stringPool = new HashMap<>(4096);
        int dedupCount = 0;

        for (ModelResourceLocation key : registry.getKeys()) {
            if (HyperCoreConfig.memory.aggressiveRamReduction && key != null) {
                internResourceLocation(key, stringPool);
            }
            IBakedModel model = registry.getObject(key);
            if (model == null) continue;

            for (EnumFacing facing : FACINGS) {
                List<BakedQuad> quads;
                try { quads = model.getQuads(null, facing, 0L); } catch (Throwable ignored) { continue; }
                if (quads == null || quads.isEmpty()) continue;

                for (int i = 0, size = quads.size(); i < size; i++) {
                    BakedQuad quad = quads.get(i);
                    if (quad == null) continue;
                    int[] data = quad.getVertexData();
                    if (data == null) continue;

                    IntArrayKey arrKey = new IntArrayKey(data);
                    int[] canonical = vertexPool.get(arrKey);
                    if (canonical == null) {
                        vertexPool.put(arrKey, data);
                    } else if (canonical != data) {
                        try { vertexDataField.set(quad, canonical); dedupCount++; } catch (IllegalAccessException ignored) {}
                    }
                }
            }
        }

        PerfStats.addDeduplicatedQuads(dedupCount);
        HyperCoreMod.LOGGER.info(
            "HyperCore RAM Optimizer: pooled {} unique vertex arrays, deduplicated {} quads, interned {} strings.",
            vertexPool.size(), dedupCount, stringPool.size()
        );
    }

    private static void internResourceLocation(ResourceLocation loc, Map<String, String> stringPool) {
        if (domainField == null || pathField == null) return;
        try {
            String d = loc.getResourceDomain();
            String p = loc.getResourcePath();
            String cd = stringPool.computeIfAbsent(d, k -> k);
            String cp = stringPool.computeIfAbsent(p, k -> k);
            if (cd != d) domainField.set(loc, cd);
            if (cp != p) pathField.set(loc, cp);
        } catch (IllegalAccessException ignored) {}
    }

    private static final class IntArrayKey {
        private final int[] data;
        private final int hash;

        IntArrayKey(int[] data) {
            this.data = data;
            this.hash = Arrays.hashCode(data);
        }

        @Override public int hashCode() { return hash; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof IntArrayKey)) return false;
            return Arrays.equals(this.data, ((IntArrayKey) obj).data);
        }
    }
}
