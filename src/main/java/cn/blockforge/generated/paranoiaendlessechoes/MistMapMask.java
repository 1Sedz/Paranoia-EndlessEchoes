package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/** Draws a black mask in the map's terrain pass without changing blocks or cached tiles. */
public final class MistMapMask {
    private MistMapMask() {}

    public static void draw(ResourceKey<Level> dimension, Matrix4f matrix, VertexConsumer vertices,
                            int originX, int originZ, double left, double top, double right, double bottom) {
        if (!Persecution.DIMENSION.equals(dimension)) return;
        var center = EchoClient.mistCenter();
        if (center == null) return;
        double cx = center.x - originX, cz = center.z - originZ, radius = Persecution.RADIUS;
        float x0 = (float) (left - originX), x1 = (float) (right - originX);
        float z0 = (float) (top - originZ), z1 = (float) (bottom - originZ);
        if (x0 >= cx + radius || x1 <= cx - radius || z0 >= cz + radius || z1 <= cz - radius) {
            quad(matrix, vertices, x0, x1, x0, x1, z0, z1);
            return;
        }
        // Trace the two sides of the circle with short trapezoids, clipped to the view.
        double start = Math.max(top - originZ, cz - radius), end = Math.min(bottom - originZ, cz + radius);
        quad(matrix, vertices, x0, x1, x0, x1, z0, (float) start);
        double width0 = halfWidth(start - cz, radius);
        for (double z = start; z < end;) {
            double next = Math.min(end, z + 2);
            double width1 = halfWidth(next - cz, radius);
            quad(matrix, vertices, x0, clip(cx - width0, x0, x1), x0, clip(cx - width1, x0, x1), (float) z, (float) next);
            quad(matrix, vertices, clip(cx + width0, x0, x1), x1, clip(cx + width1, x0, x1), x1, (float) z, (float) next);
            z = next;
            width0 = width1;
        }
        quad(matrix, vertices, x0, x1, x0, x1, (float) end, z1);
    }

    private static double halfWidth(double z, double radius) { return Math.sqrt(Math.max(0, radius * radius - z * z)); }
    private static float clip(double x, float min, float max) { return (float) Math.max(min, Math.min(x, max)); }
    private static void quad(Matrix4f m, VertexConsumer b, float l0, float r0, float l1, float r1, float z0, float z1) {
        if (z1 <= z0 || (r0 <= l0 && r1 <= l1)) return;
        b.addVertex(m, l1, z1, 0).setColor(0, 0, 0, 255);
        b.addVertex(m, r1, z1, 0).setColor(0, 0, 0, 255);
        b.addVertex(m, r0, z0, 0).setColor(0, 0, 0, 255);
        b.addVertex(m, l0, z0, 0).setColor(0, 0, 0, 255);
    }
}
