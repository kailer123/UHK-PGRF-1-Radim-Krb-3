package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import javax.print.DocFlavor;

public class Curve extends Solid {

    public static final int SEGMENTS = 100;

    protected Curve(Cubic cubic) {
        this(cubic, SEGMENTS);
    }
    protected Curve(Cubic cubic, int segments) {
        super(
            new VertexBuffer(getVertices(cubic, segments)),
            new IndexBuffer(getIndices(segments))
        );
    }

    public Curve(Mat4 mat4, Point3D[] points) {
        this(new Cubic(mat4, points));
    }

    public Curve(Mat4 mat4, Point3D[] points, int segments) {
        this(new Cubic(mat4, points), segments);
    }
    public static Point3D[] coonsThrough(Point3D start, Point3D inner1, Point3D inner2, Point3D end) {
        Vec3D s = new Vec3D(start);
        Vec3D a = new Vec3D(inner1);
        Vec3D b = new Vec3D(inner2);
        Vec3D e = new Vec3D(end);
        return new Point3D[] {
            new Point3D(s.mul(6.0).sub(a.mul(4.0)).sub(b)),
            inner1,
            inner2,
            new Point3D(e.mul(6.0).sub(a).sub(b.mul(4.0)))
        };
    }
    public static Curve coons() {
        return new Curve(
            Cubic.COONS,
            new Point3D[] {
                new Point3D(0, -5.1, 0), // počáteční bod
                new Point3D(0, -1, -0.5), // řídící bod A
                new Point3D(0, 1, 0.5), // řídící bod B
                new Point3D(0, 3.6, -2) // koncový bod
            }
        );
    }

    public static int[] getIndices() {
        return getIndices(SEGMENTS);
    }
    public static int[] getIndices(int segments) {
        int[] indices = new int[segments * 2];
        for (int i = 0; i < segments; i++) {
            indices[i * 2] = i;
            indices[i * 2 + 1] = i + 1;
        }
        return indices;
    }

    public static Point3D[] getVertices(Cubic cubic) {
        return getVertices(cubic, SEGMENTS);
    }

    public static Point3D[] getVertices(Cubic cubic, int segments) {
        Point3D[] vertices = new Point3D[segments + 1];
        for (int i = 0; i <= segments; i++) {
            vertices[i] = cubic.compute((double) i / segments);
        }
        return vertices;
    }



}
