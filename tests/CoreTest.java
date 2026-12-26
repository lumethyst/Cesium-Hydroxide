import dev.cesiumhydroxide.core.Config;
import dev.cesiumhydroxide.core.Culling;
import java.nio.file.Files;
import java.nio.file.Path;

public class CoreTest {
    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    static boolean see(double camX, double targetX, dev.cesiumhydroxide.core.Occlusion.SolidBlocks w) {
        return dev.cesiumhydroxide.core.Occlusion.visible(camX, 0.5, 0.5,
                targetX - 0.4, 0.1, -2, targetX + 0.4, 0.9, 3, w);
    }

    public static void main(String[] args) throws Exception {
        check(!Culling.beyond(64, 0, 0, 64), "edge is kept");
        check(Culling.beyond(64.1, 0, 0, 64), "past edge is culled");
        for (int percent : new int[] {0, 1, 33, 50, 99, 100}) {
            var s = new Culling.Sampler();
            int kept = 0;
            for (int i = 0; i < 1000; i++) if (s.keep(percent)) kept++;
            check(kept == percent * 10, "sampler " + percent);
        }
        // wall at x=5
        dev.cesiumhydroxide.core.Occlusion.SolidBlocks wall = (x, y, z) -> x == 5;
        check(!see(0.5, 10.5, wall), "behind wall is hidden");
        check(see(0.5, 3.5, wall), "in front of wall is visible");
        check(see(0.5, 10.5, (x, y, z) -> false), "open air is visible");
        check(see(0.5, 10.5, (x, y, z) -> x == 5 && z <= 0), "partly covered is still visible");
        check(see(0.5, 10.5, (x, y, z) -> x == 10), "own block never hides the target");
        check(see(0.5, 200.5, wall), "very long rays are skipped");
        Path file = Files.createTempDirectory("cesium").resolve("c.properties");
        check(Config.load(file).equals(Config.DEFAULT), "defaults");
        check(Files.exists(file), "file created");
        Files.writeString(file, "entityDistance=99999\nparticlePercent=abc\nentityCulling=FALSE\n");
        Config c = Config.load(file);
        check(c.entityDistance() == 512 && c.particlePercent() == 50 && !c.entityCulling(), "bad input");
        System.out.println("All core tests passed");
    }
}
