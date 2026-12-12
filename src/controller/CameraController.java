package controller;

import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import transforms.Mat4OrthoRH;
import view.Canvas;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;


public final class CameraController extends MouseAdapter {

    private Camera camera;
    private Point lastPosition;
    private final Canvas canvas;
    private Mat4 projection;
    private final Runnable onCameraChanged;
    private final double aspect;
    private final double near;
    private final double far;
    private boolean orthographic;
    private double fieldOfView;
    private double orthoHeight;

    public CameraController(Canvas canvas, Runnable onCameraChanged, double near, double far) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must be 0 < near < far");
        }
        this.canvas = canvas;
        this.onCameraChanged = onCameraChanged;
        this.aspect = (double) canvas.getRaster().getWidth() / canvas.getRaster().getHeight();
        this.near = near;
        this.far = far;
        reset();
    }

    public boolean handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(0.1);
            case KeyEvent.VK_S -> camera = camera.backward(0.1);
            case KeyEvent.VK_A -> camera = camera.left(0.1);
            case KeyEvent.VK_D -> camera = camera.right(0.1);
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(-0.05);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(0.05);
            case KeyEvent.VK_SHIFT -> camera = camera.down(0.1);
            case KeyEvent.VK_CONTROL -> camera = camera.forward(0.1);
            case KeyEvent.VK_SPACE -> camera = camera.up(0.1);
            case KeyEvent.VK_P -> toggleProjection();
            default -> {
                return false;
            }
        }
        return true;
    }

    public void reset() {
        camera = new Camera(new Vec3D(-4.5, 0.0, 1.2), 0.0, -0.22, 1.0, true);
        orthographic = false;
        fieldOfView = Math.toRadians(60.0);
        orthoHeight = 5.5;
        updateProjection();
    }

    public void setOrthographic(boolean orthographic) {
        this.orthographic = orthographic;
        updateProjection();
    }

    public void toggleProjection() {
        setOrthographic(!orthographic);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastPosition = e.getPoint();
        canvas.requestFocusInWindow();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPosition == null) {
            return;
        }

        int deltaX = e.getX() - lastPosition.x;
        int deltaY = e.getY() - lastPosition.y;
        lastPosition = e.getPoint();
        rotate(deltaX, deltaY);
        onCameraChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPosition = null;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        zoom(e.getPreciseWheelRotation());
        onCameraChanged.run();
    }
    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private void zoom(double steps) {
        double factor = Math.pow(1.1, steps);
        if (orthographic) {
            orthoHeight = Math.clamp(orthoHeight * factor, 0.5, 30.0);
        } else {
            fieldOfView = Math.clamp(fieldOfView * factor, Math.toRadians(15.0), Math.toRadians(120.0));
        }
        updateProjection();
    }
    private void updateProjection() {
        projection = orthographic
            ? new Mat4OrthoRH(orthoHeight * aspect, orthoHeight, near, far)
            : new Mat4PerspRH(fieldOfView, 1.0 / aspect, near, far);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Camera getCamera() {
        return camera;
    }

    public Mat4 getProjection() {
        return projection;
    }

    public boolean isOrthographic() {
        return orthographic;
    }
}
