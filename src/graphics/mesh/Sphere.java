package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Sphere extends Solid {
    private static final int STACKS = 10;
    private static final int SLICES = 16;
    private static final int NORTH_POLE = 0;
    private static final int SOUTH_POLE = 1;

    public Sphere() {
        this(0.4);
    }
    public Sphere(double radius) {
        super(
            new VertexBuffer(createVertices(radius)),
            new IndexBuffer(createIndices())
        );
    }
    private static Point3D[] createVertices(double radius) {
        Point3D[] vertices = new Point3D[2 + (STACKS - 1) * SLICES];
        vertices[NORTH_POLE] = new Point3D(0.0, 0.0, radius);
        vertices[SOUTH_POLE] = new Point3D(0.0, 0.0, -radius);
        for (int stack = 1; stack < STACKS; stack++) {
            double polar = Math.PI * stack / STACKS;
            for (int slice = 0; slice < SLICES; slice++) {
                double azimuth = 2.0 * Math.PI * slice / SLICES;
                vertices[index(stack, slice)] = new Point3D(
                    radius * Math.sin(polar) * Math.cos(azimuth),
                    radius * Math.sin(polar) * Math.sin(azimuth),
                    radius * Math.cos(polar)
                );
            }
        }
        return vertices;
    }
    private static int[] createIndices() {
        int[] indices = new int[(STACKS - 1) * SLICES * 2 + STACKS * SLICES * 2];
        int k = 0;
        for (int stack = 1; stack < STACKS; stack++) {
            for (int slice = 0; slice < SLICES; slice++) {
                indices[k++] = index(stack, slice);
                indices[k++] = index(stack, slice + 1);
            }
        }
        for (int slice = 0; slice < SLICES; slice++) {
            indices[k++] = NORTH_POLE;
            indices[k++] = index(1, slice);
            for (int stack = 1; stack < STACKS - 1; stack++) {
                indices[k++] = index(stack, slice);
                indices[k++] = index(stack + 1, slice);
            }
            indices[k++] = index(STACKS - 1, slice);
            indices[k++] = SOUTH_POLE;
        }
        return indices;
    }
    private static int index(int stack, int slice) {
        return 2 + (stack - 1) * SLICES + (slice % SLICES);
    }
}
