package graphics.rasterizer;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.mesh.Solid;
import graphics.viewport.Viewport;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point2D;
import transforms.Point3D;
import transforms.Vec2D;

import java.awt.Color;
import java.util.List;
import java.util.Optional;

public final class WireframeMeshRenderer implements MeshRenderer {

    private final LineRasterizer lineRasterizer;
    private final Viewport viewport;
    private boolean strictClipping = true;

    public WireframeMeshRenderer(LineRasterizer lineRasterizer, int width, int height) {
        this.lineRasterizer = lineRasterizer;
        this.viewport = new Viewport(width, height);
    }

    @Override
    public void render(Iterable<? extends Solid> solids, int color) {
        Mat4 identity = new Mat4Identity();
        for (Solid solid : solids) {
            renderSolid(solid, identity, color);
        }
    }

    private void renderSolid(Solid solid, Mat4 transform, int color) {
        IndexBuffer indices = solid.getIndexBuffer();
        VertexBuffer vertices = solid.getVertexBuffer();

        // The index buffer stores wireframe edges as pairs of vertex indices.
        for (int i = 0; i < indices.size(); i += 2) {
            Point3D point1 = vertices.get(indices.get(i)).mul(transform);
            Point3D point2 = vertices.get(indices.get(i + 1)).mul(transform);
            rasterizeClippedSegment(point1, point2, color);
        }
    }

    @Override
    public void render(Iterable<? extends Solid> solids, Color color) {
        render(solids, color.getRGB());
    }

    public void renderTransformed(Solid solid, Camera camera, Mat4 projection, int color) {
        renderTransformed(solid, new Mat4Identity(), camera, projection, color);
    }

    public void renderTransformed(Solid solid, Mat4 model, Camera camera, Mat4 projection, int color) {
        renderTransformed(List.of(solid), model, camera, projection, color);
    }

    private void rasterizeClippedSegment(Point3D clipPoint1, Point3D clipPoint2, int color) {
        // Clip in homogeneous clip space before mapping the endpoints to screen pixels.
        clip(clipPoint1, clipPoint2).ifPresent(segment -> {
            Point2D point1 = viewport.toWindow(segment.start());
            Point2D point2 = viewport.toWindow(segment.end());
            lineRasterizer.rasterize(point1, point2, color);
        });
    }

    private Optional<LineClipper.ClippedSegment> clip(Point3D start, Point3D end) {
        return strictClipping ? LineClipper.clipStrict(start, end) : LineClipper.clip(start, end);
    }
    public boolean isStrictClipping() {
        return strictClipping;
    }

    public void setStrictClipping(boolean strictClipping) {
        this.strictClipping = strictClipping;
    }
    public void renderLine(Point3D point1, Point3D point2, Camera camera, Mat4 projection, int color) {
        // Lines such as the scene axes use view and projection transforms, with no object model transform.
        Mat4 viewProjection = camera.getViewMatrix().mul(projection);
        rasterizeClippedSegment(point1.mul(viewProjection), point2.mul(viewProjection), color);
    }

    public Optional<Vec2D> projectToWindow(Point3D point, Camera camera, Mat4 projection) {
        Point3D clipPoint = point.mul(camera.getViewMatrix().mul(projection));
        if (!LineClipper.isInside(clipPoint)) {
            return Optional.empty();
        }
        return viewport.toWindow(clipPoint).dehomog();
    }
    public record ScreenHit(double edgeDistance, boolean insideBounds) {}
    public ScreenHit hitTest(Solid solid, Mat4 model, Camera camera, Mat4 projection, double x, double y) {
        Mat4 transform = model.mul(camera.getViewMatrix()).mul(projection);
        IndexBuffer indices = solid.getIndexBuffer();
        VertexBuffer vertices = solid.getVertexBuffer();
        double best = Double.POSITIVE_INFINITY;
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < indices.size(); i += 2) {
            Point3D point1 = vertices.get(indices.get(i)).mul(transform);
            Point3D point2 = vertices.get(indices.get(i + 1)).mul(transform);
            var segment = clip(point1, point2);
            if (segment.isEmpty()) {
                continue;
            }
            Vec2D start = viewport.toWindow(segment.get().start()).dehomog().orElse(null);
            Vec2D end = viewport.toWindow(segment.get().end()).dehomog().orElse(null);
            if (start != null && end != null) {
                best = Math.min(best, distanceToSegment(x, y, start, end));
                minX = Math.min(minX, Math.min(start.getX(), end.getX()));
                minY = Math.min(minY, Math.min(start.getY(), end.getY()));
                maxX = Math.max(maxX, Math.max(start.getX(), end.getX()));
                maxY = Math.max(maxY, Math.max(start.getY(), end.getY()));
            }
        }
        return new ScreenHit(best, x >= minX && x <= maxX && y >= minY && y <= maxY);
    }
    private static double distanceToSegment(double x, double y, Vec2D start, Vec2D end) {
        double dx = end.getX() - start.getX();
        double dy = end.getY() - start.getY();
        double lengthSquared = dx * dx + dy * dy;
        double t = lengthSquared == 0.0
            ? 0.0
            : Math.clamp(((x - start.getX()) * dx + (y - start.getY()) * dy) / lengthSquared, 0.0, 1.0);
        return Math.hypot(x - (start.getX() + t * dx), y - (start.getY() + t * dy));
    }
    public void renderTransformed(Iterable<? extends Solid> solids, Camera camera, Mat4 projection, int color) {
        renderTransformed(solids, new Mat4Identity(), camera, projection, color);
    }

    public void renderTransformed(Iterable<? extends Solid> solids, Mat4 model, Camera camera, Mat4 projection, int color) {
        // Transform vertices through model, view, and projection space before clipping and rasterization.
        Mat4 transform = model.mul(camera.getViewMatrix()).mul(projection);
        for (Solid solid : solids) {
            renderSolid(solid, transform, color);
        }
    }

}
