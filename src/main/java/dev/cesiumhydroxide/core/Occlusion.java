package dev.cesiumhydroxide.core;

/** Line-of-sight test on the block grid. No Minecraft imports. */
public final class Occlusion {
    private Occlusion() {}

    /** Rays longer than this are not traced; the target counts as visible. */
    static final double MAX_RAY = 96;

    public interface SolidBlocks {
        boolean isSolid(int x, int y, int z);
    }

    /**
     * True if the camera can see the centre or any corner of the box.
     * Errs on the side of "visible".
     */
    public static boolean visible(double camX, double camY, double camZ,
                                  double minX, double minY, double minZ,
                                  double maxX, double maxY, double maxZ,
                                  SolidBlocks world) {
        double cx = (minX + maxX) / 2, cy = (minY + maxY) / 2, cz = (minZ + maxZ) / 2;
        double dx = cx - camX, dy = cy - camY, dz = cz - camZ;
        if (dx * dx + dy * dy + dz * dz > MAX_RAY * MAX_RAY) return true;
        // blocks touched by the box itself never hide it
        int[] own = {floor(minX), floor(minY), floor(minZ), floor(maxX), floor(maxY), floor(maxZ)};
        if (clear(camX, camY, camZ, cx, cy, cz, own, world)) return true;
        for (int i = 0; i < 8; i++) {
            if (clear(camX, camY, camZ,
                    (i & 1) == 0 ? minX : maxX,
                    (i & 2) == 0 ? minY : maxY,
                    (i & 4) == 0 ? minZ : maxZ, own, world)) return true;
        }
        return false;
    }

    /** Walks every block the segment passes through (Amanatides-Woo). */
    private static boolean clear(double fx, double fy, double fz, double tx, double ty, double tz,
                                 int[] own, SolidBlocks world) {
        int x = floor(fx), y = floor(fy), z = floor(fz);
        double dx = tx - fx, dy = ty - fy, dz = tz - fz;
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double stepX = dx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dx);
        double stepY = dy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dy);
        double stepZ = dz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dz);
        double nextX = dx == 0 ? Double.POSITIVE_INFINITY : (dx > 0 ? x + 1 - fx : fx - x) * stepX;
        double nextY = dy == 0 ? Double.POSITIVE_INFINITY : (dy > 0 ? y + 1 - fy : fy - y) * stepY;
        double nextZ = dz == 0 ? Double.POSITIVE_INFINITY : (dz > 0 ? z + 1 - fz : fz - z) * stepZ;
        boolean start = true;
        while (true) {
            if (x >= own[0] && x <= own[3] && y >= own[1] && y <= own[4]
                    && z >= own[2] && z <= own[5]) return true;
            // the camera's own block is ignored
            if (!start && world.isSolid(x, y, z)) return false;
            start = false;
            if (Math.min(nextX, Math.min(nextY, nextZ)) > 1) return true;
            if (nextX <= nextY && nextX <= nextZ) {
                x += sx;
                nextX += stepX;
            } else if (nextY <= nextZ) {
                y += sy;
                nextY += stepY;
            } else {
                z += sz;
                nextZ += stepZ;
            }
        }
    }

    private static int floor(double v) {
        return (int) Math.floor(v);
    }
}
