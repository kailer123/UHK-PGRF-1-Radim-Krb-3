package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;
import java.util.function.DoubleFunction;

public final class ParametricCurve extends Solid {
    public ParametricCurve(DoubleFunction<Point3D> function, double tMin, double tMax, int segments) {
        super(
            new VertexBuffer(createVertices(function, tMin, tMax, segments)),
            new IndexBuffer(createIndices(segments))
        );
    }

    public static ParametricCurve viviani(double a, int segments) {
        return new ParametricCurve(
            t -> new Point3D(
                a * (1.0 + Math.cos(t)),
                a * Math.sin(t),
                2.0 * a * Math.sin(t / 2.0)
            ),
            -2.0 * Math.PI,
            2.0 * Math.PI,
            segments
        );
    }

    private static Point3D[] createVertices(DoubleFunction<Point3D> function, double tMin, double tMax, int segments) {
        Point3D[] vertices = new Point3D[segments + 1];
        for (int i = 0; i <= segments; i++) {
            double t = tMin + (tMax - tMin) * i / segments;
            vertices[i] = function.apply(t);
        }
        return vertices;
    }
    private static int[] createIndices(int segments) {
        int[] indices = new int[segments * 2];
        for (int i = 0; i < segments; i++) {
            indices[i * 2] = i;
            indices[i * 2 + 1] = i + 1;
        }
        return indices;
    }
}
