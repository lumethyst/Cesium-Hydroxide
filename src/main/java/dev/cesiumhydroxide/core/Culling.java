package dev.cesiumhydroxide.core;

/** Pure math shared by all modules. */
public final class Culling {
    private Culling() {}

    public static boolean beyond(double dx, double dy, double dz, int maxDistance) {
        return dx * dx + dy * dy + dz * dz > (double) maxDistance * maxDistance;
    }

    /** Keeps exactly {@code percent} out of every 100 calls, spread evenly. */
    public static final class Sampler {
        private int acc;

        public boolean keep(int percent) {
            acc += percent;
            if (acc >= 100) {
                acc -= 100;
                return true;
            }
            return false;
        }
    }
}
