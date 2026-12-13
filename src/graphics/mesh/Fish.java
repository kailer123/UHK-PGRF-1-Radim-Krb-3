package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public final class Fish extends Solid {

    private static final int RING_SEGMENTS = 12;
    private static final int EYE_SEGMENTS = 8;
    private static final double EYE_RADIUS = 0.025;
    private static final double NOSE = 0.55;
    private static final double TAIL_JOINT = -0.48;
    private static final double[][] BODY = {
        {0.45, 0.08, 0.05},
        {0.30, 0.16, 0.09},
        {0.10, 0.20, 0.11},
        {-0.10, 0.18, 0.10},
        {-0.28, 0.12, 0.07},
        {-0.42, 0.05, 0.03}
    };

    private record Mesh(VertexBuffer vertices, IndexBuffer indices) {}
    public Fish() {
        this(createMesh());
    }

    private Fish(Mesh mesh) {
        super(mesh.vertices(), mesh.indices());
    }

    private static Mesh createMesh() {
        List<Point3D> vertices = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        int nose = add(vertices, new Point3D(0.0, NOSE, 0.0));
        int tail = add(vertices, new Point3D(0.0, TAIL_JOINT, 0.0));

        int[][] rings = new int[BODY.length][RING_SEGMENTS];
        for (int r = 0; r < BODY.length; r++) {
            double y = BODY[r][0];
            double halfHeight = BODY[r][1];
            double halfWidth = BODY[r][2];
            for (int s = 0; s < RING_SEGMENTS; s++) {
                double angle = 2.0 * Math.PI * s / RING_SEGMENTS;
                rings[r][s] = add(vertices, new Point3D(halfWidth * Math.cos(angle), y, halfHeight * Math.sin(angle)));
            }
        }
        for (int r = 0; r < BODY.length; r++) {
            for (int s = 0; s < RING_SEGMENTS; s++) {
                edge(indices, rings[r][s], rings[r][(s + 1) % RING_SEGMENTS]);
            }
        }
        for (int s = 0; s < RING_SEGMENTS; s++) {
            edge(indices, nose, rings[0][s]);
            for (int r = 0; r + 1 < BODY.length; r++) {
                edge(indices, rings[r][s], rings[r + 1][s]);
            }
            edge(indices, rings[BODY.length - 1][s], tail);
        }

        polyline(vertices, indices, true,
            new Point3D(0.0, TAIL_JOINT, 0.0),
            new Point3D(0.0, -0.78, 0.24),
            new Point3D(0.0, -0.64, 0.0),
            new Point3D(0.0, -0.78, -0.22));

        polyline(vertices, indices, false,
            new Point3D(0.0, 0.18, 0.19),
            new Point3D(0.0, -0.10, 0.38),
            new Point3D(0.0, -0.18, 0.16));

        for (double side : new double[] {-1.0, 1.0}) {
            polyline(vertices, indices, true,
                new Point3D(side * 0.10, 0.20, -0.06),
                new Point3D(side * 0.24, 0.02, -0.16),
                new Point3D(side * 0.09, 0.06, -0.10));
            addEye(vertices, indices, side);
        }

        return new Mesh(
            new VertexBuffer(vertices.toArray(Point3D[]::new)),
            new IndexBuffer(indices.stream().mapToInt(Integer::intValue).toArray())
        );
    }

    private static void addEye(List<Point3D> vertices, List<Integer> indices, double side) {
        double centerY = 0.38;
        double centerZ = 0.03;
        double surfaceX = side * 0.072;
        int first = vertices.size();
        for (int s = 0; s < EYE_SEGMENTS; s++) {
            double angle = 2.0 * Math.PI * s / EYE_SEGMENTS;
            add(vertices, new Point3D(surfaceX, centerY + EYE_RADIUS * Math.cos(angle), centerZ + EYE_RADIUS * Math.sin(angle)));
        }
        for (int s = 0; s < EYE_SEGMENTS; s++) {
            edge(indices, first + s, first + (s + 1) % EYE_SEGMENTS);
        }
    }
    private static void polyline(List<Point3D> vertices, List<Integer> indices, boolean closed, Point3D... points) {
        int first = vertices.size();
        for (Point3D point : points) {
            add(vertices, point);
        }
        for (int i = 0; i + 1 < points.length; i++) {
            edge(indices, first + i, first + i + 1);
        }
        if (closed) {
            edge(indices, first + points.length - 1, first);
        }
    }

    private static int add(List<Point3D> vertices, Point3D point) {
        vertices.add(point);
        return vertices.size() - 1;
    }
    private static void edge(List<Integer> indices, int a, int b) {
        indices.add(a);
        indices.add(b);
    }
}
