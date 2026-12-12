package graphics.mesh;
import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;
public final class Cylinder extends Solid {
    private static final int SEGMENTS = 16;

    public Cylinder() {
        this(0.35, 0.9);
    }

    public Cylinder(double radius, double height) {
        super(
            new VertexBuffer(createVertices(radius, height)),
            new IndexBuffer(createIndices())
        );
    }
    private static Point3D[] createVertices(double radius, double height) {
        Point3D[] vertices = new Point3D[SEGMENTS * 2];
        for (int i = 0; i < SEGMENTS; i++) {
            double angle = 2.0 * Math.PI * i / SEGMENTS;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vertices[i] = new Point3D(x, y, -height / 2.0);
            vertices[i + SEGMENTS] = new Point3D(x, y, height / 2.0);
        }
        return vertices;
    }

    private static int[] createIndices() {
        int[] indices = new int[SEGMENTS * 6];
        int k = 0;
        for (int i = 0; i < SEGMENTS; i++) {
            int next = (i + 1) % SEGMENTS;
            indices[k++] = i;
            indices[k++] = next;
            indices[k++] = i + SEGMENTS;
            indices[k++] = next + SEGMENTS;
            indices[k++] = i;
            indices[k++] = i + SEGMENTS;
        }
        return indices;
    }
}
