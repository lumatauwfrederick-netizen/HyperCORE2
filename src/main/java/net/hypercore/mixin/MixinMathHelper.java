package net.hypercore.mixin;

import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MathHelper.class)
public class MixinMathHelper {

    @Shadow @Final private static float[] SIN_TABLE;

    /** @author HyperCore @reason Fast bitmask trig lookup. */
    @Overwrite
    public static float sin(float value) {
        return SIN_TABLE[(int) (value * 10430.378F) & 65535];
    }

    /** @author HyperCore @reason Fast bitmask trig lookup. */
    @Overwrite
    public static float cos(float value) {
        return SIN_TABLE[(int) (value * 10430.378F + 16384.0F) & 65535];
    }

    /** @author HyperCore @reason Fast branchless floor. */
    @Overwrite
    public static int floor(double value) {
        int i = (int) value;
        return value < (double) i ? i - 1 : i;
    }
}
