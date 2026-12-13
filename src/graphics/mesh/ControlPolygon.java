package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;
import transforms.Vec3D;
import java.util.ArrayList;
import java.util.List;

public final class ControlPolygon extends Solid {

    private static final double MARKER_SIZE = 0.04;

    private ControlPolygon(List<Point3D> vertices, List<Integer> indices) {
        super(
            new VertexBuffer(vertices.toArray(Point3D[]::new)),
            new IndexBuffer(indices.stream().mapToInt(Integer::intValue).toArray())
        );
    }
    public static ControlPolygon polyline(Point3D... points) {
        List<Point3D> vertices = new ArrayList<>(List.of(points));
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i + 1 < points.length; i++) {
            indices.add(i);
            indices.add(i + 1);
        }
        addMarkers(vertices, indices, points);
        return new ControlPolygon(vertices, indices);
    }
    public static ControlPolygon tangents(Point3D start, Point3D end, Point3D startTangent, Point3D endTangent) {
        Point3D startHandle = new Point3D(new Vec3D(start).add(new Vec3D(startTangent).mul(1.0 / 3.0)));
        Point3D endHandle = new Point3D(new Vec3D(end).sub(new Vec3D(endTangent).mul(1.0 / 3.0)));
        List<Point3D> vertices = new ArrayList<>(List.of(start, startHandle, end, endHandle));
        List<Integer> indices = new ArrayList<>(List.of(0, 1, 2, 3));
        addMarkers(vertices, indices, start, startHandle, end, endHandle);
        return new ControlPolygon(vertices, indices);
    }
    private static void addMarkers(List<Point3D> vertices, List<Integer> indices, Point3D... points) {
        Vec3D[] axes = {
            new Vec3D(MARKER_SIZE, 0.0, 0.0),
            new Vec3D(0.0, MARKER_SIZE, 0.0),
            new Vec3D(0.0, 0.0, MARKER_SIZE)
        };
        for (Point3D point : points) {
            Vec3D center = new Vec3D(point);
            for (Vec3D axis : axes) {
                indices.add(vertices.size());
                vertices.add(new Point3D(center.sub(axis)));
                indices.add(vertices.size());
                vertices.add(new Point3D(center.add(axis)));
            }
        }
    }
}
