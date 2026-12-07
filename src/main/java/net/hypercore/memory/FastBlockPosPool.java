package net.hypercore.memory;

import net.minecraft.util.math.BlockPos;

public final class FastBlockPosPool {

    private static final int POOL_SIZE = 16;
    private static final ThreadLocal<BlockPos.MutableBlockPos[]> RING = ThreadLocal.withInitial(() -> {
        BlockPos.MutableBlockPos[] arr = new BlockPos.MutableBlockPos[POOL_SIZE];
        for (int i = 0; i < POOL_SIZE; i++) {
            arr[i] = new BlockPos.MutableBlockPos();
        }
        return arr;
    });
    private static final ThreadLocal<Integer> INDEX = ThreadLocal.withInitial(() -> 0);

    private FastBlockPosPool() {}

    public static BlockPos.MutableBlockPos borrow(int x, int y, int z) {
        int idx = INDEX.get();
        BlockPos.MutableBlockPos[] arr = RING.get();
        BlockPos.MutableBlockPos pos = arr[idx];
        INDEX.set((idx + 1) & (POOL_SIZE - 1));
        return pos.setPos(x, y, z);
    }
}
