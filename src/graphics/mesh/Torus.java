package graphics.mesh;
import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Torus extends Solid {
    private static final int MAJOR_SEGMENTS = 24;
    private static final int MINOR_SEGMENTS = 12;
    public Torus() {
        this(0.45, 0.15);
    }
    public Torus(double majorRadius, double minorRadius) {
        super(
            new VertexBuffer(createVertices(majorRadius, minorRadius)),
            new IndexBuffer(createIndices())
        );
    }

    private static Point3D[] createVertices(double majorRadius, double minorRadius) {
        Point3D[] vertices = new Point3D[MAJOR_SEGMENTS * MINOR_SEGMENTS];
        for (int i = 0; i < MAJOR_SEGMENTS; i++) {
            double u = 2.0 * Math.PI * i / MAJOR_SEGMENTS;
            for (int j = 0; j < MINOR_SEGMENTS; j++) {
                double v = 2.0 * Math.PI * j / MINOR_SEGMENTS;
                double distance = majorRadius + minorRadius * Math.cos(v);
                vertices[index(i, j)] = new Point3D(
                    distance * Math.cos(u),
                    distance * Math.sin(u),
                    minorRadius * Math.sin(v)
                );
            }
        }
        return vertices;
    }
    private static int[] createIndices() {
        int[] indices = new int[MAJOR_SEGMENTS * MINOR_SEGMENTS * 4];
        int k = 0;
        for (int i = 0; i < MAJOR_SEGMENTS; i++) {
            for (int j = 0; j < MINOR_SEGMENTS; j++) {
                indices[k++] = index(i, j);
                indices[k++] = index(i, j + 1);
                indices[k++] = index(i, j);
                indices[k++] = index(i + 1, j);
            }
        }
        return indices;
    }

    private static int index(int i, int j) {
        return (i % MAJOR_SEGMENTS) * MINOR_SEGMENTS + (j % MINOR_SEGMENTS);
    }
}
