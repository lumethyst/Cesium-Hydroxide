package dev.cesiumhydroxide;

import dev.cesiumhydroxide.core.Occlusion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Adapts a Minecraft level to the version-independent occlusion test. */
public final class WorldView {
    private WorldView() {}

    public static Occlusion.SolidBlocks of(Level level) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        return (x, y, z) -> level.getBlockState(pos.set(x, y, z)).isSolidRender();
    }
}
