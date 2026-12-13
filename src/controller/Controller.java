package controller;

import graphics.mesh.Arrow;
import graphics.mesh.ControlPolygon;
import graphics.mesh.Cube;
import graphics.mesh.Curve;
import graphics.mesh.Solid;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import graphics.mesh.Torus;
import graphics.mesh.Cylinder;
import graphics.mesh.Fish;
import graphics.mesh.ParametricCurve;
import graphics.mesh.Pyramid;
import graphics.mesh.Sphere;
import transforms.*;
import view.Canvas;
import view.gui.Toolbar;
import view.gui.CheckBox;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    private static final double MOVE_STEP = 0.1;
    private static final double ROTATION_STEP = Math.toRadians(5.0);
    private static final double SCALE_STEP = 1.1;
    private static final double PICK_TOLERANCE = 8.0;
    private static final int SELECTED_COLOR = Color.yellow.getRGB();
    private static final double ANIMATION_SPEED = Math.toRadians(90.0);
    private static final int PANEL_PADDING = 8;

    private static final class SceneItem {
        private final String name;
        private final Mat4 initialModel;
        private final int color;
        private final CheckBox visibility;
        private final boolean defaultVisible;
        private final Solid guide;
        private final IntFunction<Solid> curveFactory;
        private Solid solid;

        SceneItem(String name, Solid solid, Mat4 initialModel, int color, CheckBox visibility, Solid guide, IntFunction<Solid> curveFactory) {
            this.name = name;
            this.solid = solid;
            this.initialModel = initialModel;
            this.color = color;
            this.visibility = visibility;
            this.defaultVisible = visibility.isSelected();
            this.guide = guide;
            this.curveFactory = curveFactory;
        }
        String name() {
            return name;
        }
        Solid solid() {
            return solid;
        }
        int color() {
            return color;
        }
        CheckBox visibility() {
            return visibility;
        }
        Solid guide() {
            return guide;
        }

        void reset() {
            solid.setModel(initialModel);
            visibility.setSelected(defaultVisible);
        }
        void setSegments(int segments) {
            if (curveFactory == null) {
                return;
            }
            Mat4 model = solid.getModel();
            solid = curveFactory.apply(segments);
            solid.setModel(model);
        }
    }
    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;
    private final List<SceneItem> items = new ArrayList<>();
    private SceneItem selected;
    private CheckBox guidesOption;
    private final Set<SceneItem> animated = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Timer animationTimer = new Timer(16, _ -> animate());
    private long lastAnimationTime;
    private boolean helpVisible = true;

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        this.canvas.setFocusTraversalKeysEnabled(false);
        this.meshRenderer = new WireframeMeshRenderer(
            new GraphicsLineRasterizer(canvas.getRaster()),
            canvas.getRaster().getWidth(),
            canvas.getRaster().getHeight()
        );
        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);

        addItem("Šipka", new Arrow(), new Mat4Identity(), Color.white, toolbar.getArrowCheckBox());
        Mat4 cubeModel = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, -1.2, 0.0));
        addItem("Krychle", new Cube(), cubeModel, new Color(0xFF7043), registerShape("Krychle", true));
        addItem("Pyramida", new Pyramid(), new Mat4Transl(0.0, 1.2, 0.0),
            new Color(0x4FC3F7), registerShape("Pyramida", true));
        addItem("Válec", new Cylinder(), new Mat4Transl(0.0, 2.4, 0.0),
            new Color(0xF06292), registerShape("Válec", true));
        addItem("Torus", new Torus(),
            new Mat4RotY(Math.toRadians(75.0)).mul(new Mat4Transl(0.0, -2.4, 0.0)),
            new Color(0x81C784), registerShape("Torus", true));
        Mat4 sphereModel = new Mat4Transl(1.5, 0.0, 0.9);
        addItem("Koule", new Sphere(0.4), sphereModel, new Color(0xBA68C8), registerShape("Koule", true));
        addCurve("Vivianiho křivka", segments -> ParametricCurve.viviani(0.2, segments), sphereModel,
            new Color(0xFFAB00), registerShape("Vivianiho křivka", true), null);
        addItem("Ryba", new Fish(), new Mat4Transl(0.0, 0.0, 1.8),
            new Color(0xFF8A80), registerShape("Ryba", true));
        addCubics(cubeModel);
    }
    private void addCubics(Mat4 cubeModel) {
        Point3D start = new Point3D(-0.35, -0.35, -0.35);
        Point3D end = new Point3D(0.35, 0.35, 0.35);

        Point3D[] bezier = {
            start,
            new Point3D(1.3, -1.0, -0.6),
            new Point3D(-0.6, 1.0, 1.6),
            end
        };
        addCurve("Bézierova kubika", segments -> new Curve(Cubic.BEZIER, bezier, segments), cubeModel,
            new Color(0x00E5FF), registerShape("Bézierova kubika", true), ControlPolygon.polyline(bezier));

        Point3D[] ferguson = {
            start,
            end,
            new Point3D(-1.0, -1.5, 2.8),
            new Point3D(2.0, 0.5, -2.0)
        };
        addCurve("Fergusonova kubika", segments -> new Curve(Cubic.FERGUSON, ferguson, segments), cubeModel,
            new Color(0x69F0AE), registerShape("Fergusonova kubika", true),
            ControlPolygon.tangents(ferguson[0], ferguson[1], ferguson[2], ferguson[3]));

        Point3D[] coons = Curve.coonsThrough(
            start,
            new Point3D(-0.5, 1.0, -0.6),
            new Point3D(0.9, -0.6, 1.1),
            end
        );
        addCurve("Coonsova kubika", segments -> new Curve(Cubic.COONS, coons, segments), cubeModel,
            new Color(0xEA80FC), registerShape("Coonsova kubika", true), ControlPolygon.polyline(coons));

        guidesOption = registerShape("Řídicí body všech kubik", false);
    }

    private CheckBox registerShape(String name, boolean visible) {
        toolbar.registerShapeOption(name);
        CheckBox option = toolbar.getShapeOptions().get(name);
        option.setSelected(visible);
        return option;
    }
    private void addItem(String name, Solid solid, Mat4 model, Color color, CheckBox visibility) {
        addItem(new SceneItem(name, solid, model, color.getRGB(), visibility, null, null));
    }
    private void addCurve(String name, IntFunction<Solid> factory, Mat4 model, Color color, CheckBox visibility, Solid guide) {
        Solid curve = factory.apply(toolbar.getPrecisionSlider().getValue());
        addItem(new SceneItem(name, curve, model, color.getRGB(), visibility, guide, factory));
    }

    private void addItem(SceneItem item) {
        item.reset();
        items.add(item);
    }

    private void updateCurvePrecision() {
        int segments = toolbar.getPrecisionSlider().getValue();
        for (SceneItem item : items) {
            item.setSegments(segments);
        }
        render();
    }
    public void init() {
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> renderAndFocusCanvas());
        toolbar.getArrowCheckBox().addActionListener(_ -> render());
        toolbar.getOrthoCheckBox().addActionListener(_ -> {
            cameraController.setOrthographic(toolbar.getOrthoCheckBox().isSelected());
            renderAndFocusCanvas();
        });
        toolbar.getResetButton().addActionListener(_ -> {
            resetScene();
            restoreCanvasFocus();
        });
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getPrecisionSlider().addChangeListener(_ -> updateCurvePrecision());
        toolbar.getShapeOptions().values().forEach(option -> option.addActionListener(_ -> render()));
    }
    private void renderAndFocusCanvas() {
        render();
        restoreCanvasFocus();
    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
            toolbar.getShapesButton(), 0,
            toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreCanvasFocus() {
        SwingUtilities.invokeLater(canvas::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreCanvasFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {}

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreCanvasFocus();
            }
        });
    }

    private void registerResetShortcut() {
        // A window-level binding lets R reset the scene even when the canvas does not have focus.
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (handleSceneKey(e) || cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                }
            }
        });

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    select(pick(e.getX(), e.getY()));
                }
            }
        });
        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
        canvas.addMouseWheelListener(cameraController);
    }

    private SceneItem pick(int x, int y) {
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();
        SceneItem best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (SceneItem item : items) {
            if (!item.visibility().isSelected()) {
                continue;
            }
            var hit = meshRenderer.hitTest(item.solid(), item.solid().getModel(), camera, projection, x, y);
            double score;
            if (hit.edgeDistance() <= PICK_TOLERANCE) {
                score = hit.edgeDistance();
            } else if (hit.insideBounds()) {
                score = PICK_TOLERANCE + hit.edgeDistance();
            } else {
                continue;
            }
            if (score < bestScore) {
                bestScore = score;
                best = item;
            }
        }
        return best;
    }

    private void select(SceneItem item) {
        selected = item;
        render();
    }

    private void selectNext() {
        List<SceneItem> visible = items.stream().filter(item -> item.visibility().isSelected()).toList();
        if (visible.isEmpty()) {
            selected = null;
            return;
        }
        int index = visible.indexOf(selected);
        selected = visible.get((index + 1) % visible.size());
    }

    private boolean handleSceneKey(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_TAB) {
            selectNext();
            return true;
        }
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            selected = null;
            return true;
        }
        if (e.getKeyCode() == KeyEvent.VK_C) {
            meshRenderer.setStrictClipping(!meshRenderer.isStrictClipping());
            return true;
        }
        if (e.getKeyCode() == KeyEvent.VK_H) {
            helpVisible = !helpVisible;
            return true;
        }
        if (e.getKeyCode() == KeyEvent.VK_X) {
            toolbar.getAxesCheckBox().setSelected(!toolbar.getAxesCheckBox().isSelected());
            return true;
        }
        if (selected == null) {
            return false;
        }
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            toggleAnimation(selected);
            return true;
        }
        double azimuth = cameraController.getCamera().getAzimuth();
        Vec3D right = new Vec3D(Math.sin(azimuth), -Math.cos(azimuth), 0.0);
        Vec3D forward = new Vec3D(Math.cos(azimuth), Math.sin(azimuth), 0.0);
        Vec3D up = new Vec3D(0.0, 0.0, 1.0);

        char keyChar = e.getKeyChar();
        if (keyChar == '+' || keyChar == '=' || e.getKeyCode() == KeyEvent.VK_ADD) {
            scale(SCALE_STEP);
            return true;
        }
        if (keyChar == '-' || e.getKeyCode() == KeyEvent.VK_SUBTRACT) {
            scale(1.0 / SCALE_STEP);
            return true;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT -> translate(right.mul(-MOVE_STEP));
            case KeyEvent.VK_RIGHT -> translate(right.mul(MOVE_STEP));
            case KeyEvent.VK_UP -> translate(up.mul(MOVE_STEP));
            case KeyEvent.VK_DOWN -> translate(up.mul(-MOVE_STEP));
            case KeyEvent.VK_PAGE_UP -> translate(forward.mul(MOVE_STEP));
            case KeyEvent.VK_PAGE_DOWN -> translate(forward.mul(-MOVE_STEP));
            case KeyEvent.VK_U -> rotate(new Mat4RotX(-ROTATION_STEP));
            case KeyEvent.VK_O -> rotate(new Mat4RotX(ROTATION_STEP));
            case KeyEvent.VK_I -> rotate(new Mat4RotY(-ROTATION_STEP));
            case KeyEvent.VK_K -> rotate(new Mat4RotY(ROTATION_STEP));
            case KeyEvent.VK_J -> rotate(new Mat4RotZ(-ROTATION_STEP));
            case KeyEvent.VK_L -> rotate(new Mat4RotZ(ROTATION_STEP));
            default -> {
                return false;
            }
        }
        return true;
    }

    private void translate(Vec3D offset) {
        Solid solid = selected.solid();
        solid.setModel(solid.getModel().mul(new Mat4Transl(offset)));
    }

    private void rotate(Mat4 rotation) {
        rotateAroundCenter(selected.solid(), rotation);
    }
    private void rotateAroundCenter(Solid solid, Mat4 rotation) {
        Vec3D center = solid.getModel().getTranslate();
        solid.setModel(solid.getModel()
            .mul(new Mat4Transl(center.opposite()))
            .mul(rotation)
            .mul(new Mat4Transl(center)));
    }

    private void scale(double factor) {
        Solid solid = selected.solid();
        solid.setModel(new Mat4Scale(factor).mul(solid.getModel()));
    }

    private void toggleAnimation(SceneItem item) {
        if (!animated.remove(item)) {
            animated.add(item);
        }
        if (animated.isEmpty()) {
            animationTimer.stop();
        } else if (!animationTimer.isRunning()) {
            lastAnimationTime = System.nanoTime();
            animationTimer.start();
        }
    }
    private void animate() {
        long now = System.nanoTime();
        double seconds = (now - lastAnimationTime) / 1e9;
        lastAnimationTime = now;
        for (SceneItem item : animated) {
            if (item.visibility().isSelected()) {
                rotateAroundCenter(item.solid(), new Mat4RotZ(ANIMATION_SPEED * seconds));
            }
        }
        render();
    }
    private void render() {
        if (selected != null && !selected.visibility().isSelected()) {
            selected = null;
        }
        toolbar.getOrthoCheckBox().setSelected(cameraController.isOrthographic());
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        for (SceneItem item : items) {
            boolean showGuide = item == selected || guidesOption.isSelected();
            if (item.guide() != null && item.visibility().isSelected() && showGuide) {
                int base = item == selected ? SELECTED_COLOR : item.color();
                int color = new Color(base).darker().darker().getRGB();
                meshRenderer.renderTransformed(item.guide(), item.solid().getModel(), camera, projection, color);
            }
        }
        for (SceneItem item : items) {
            if (item.visibility().isSelected() && item != selected) {
                meshRenderer.renderTransformed(item.solid(), item.solid().getModel(), camera, projection, item.color());
            }
        }
        if (selected != null) {
            meshRenderer.renderTransformed(selected.solid(), selected.solid().getModel(), camera, projection, SELECTED_COLOR);
        }

        // Draw the X, Y, and Z axes only when selected; apply view and projection, but no object model transform.
        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
            drawAxisLabel("X", new Point3D(1.25, 0.0, 0.0), Color.red, camera, projection);
            drawAxisLabel("Y", new Point3D(0.0, 1.25, 0.0), Color.green, camera, projection);
            drawAxisLabel("Z", new Point3D(0.0, 0.0, 1.25), Color.blue, camera, projection);
        }
        drawOverlay();
        canvas.repaint();
    }

    private void drawAxisLabel(String label, Point3D position, Color color, Camera camera, Mat4 projection) {
        meshRenderer.projectToWindow(position, camera, projection).ifPresent(point -> {
            Graphics2D graphics = canvas.getRaster().createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                graphics.setColor(color);
                int width = graphics.getFontMetrics().stringWidth(label);
                int ascent = graphics.getFontMetrics().getAscent();
                graphics.drawString(label, (int) Math.round(point.getX()) - width / 2, (int) Math.round(point.getY()) + ascent / 2);
            } finally {
                graphics.dispose();
            }
        });
    }
    private void drawOverlay() {
        Camera camera = cameraController.getCamera();
        Vec3D position = camera.getPosition();
        String[] status = {
            "Vybráno: " + (selected == null ? "nic" : selected.name())
                + (selected != null && animated.contains(selected) ? " (animace)" : ""),
            "Projekce: " + (cameraController.isOrthographic() ? "ortogonální" : "perspektivní"),
            "Ořezání: " + (meshRenderer.isStrictClipping() ? "přísné" : "úseček"),
            "Animovaná tělesa: " + animated.size(),
            "Přesnost křivek: " + toolbar.getPrecisionSlider().getValue(),
            String.format("Kamera: [%.1f, %.1f, %.1f]  azimut %.0f°", position.getX(), position.getY(), position.getZ(),
                Math.toDegrees(camera.getAzimuth()))
        };
        String[] help = helpVisible
            ? new String[] {
                "Výběr tělesa: klik myší / Tab   Zrušit výběr: Esc",
                "Posun: šipky, PgUp/PgDn   Rotace: U/O (X), I/K (Y), J/L (Z)   Měřítko: +/-",
                "Animace vybraného tělesa: mezerník",
                "Kamera: W/S, A/D, Shift/Ctrl (nahoru/dolů), Q/E, tažení myší, kolečko = zoom",
                "Projekce: P   Ořezání: C   Osy: X   Reset: R   Nápověda: H"
            }
            : new String[] {"Nápověda: H"};
        Graphics2D graphics = canvas.getRaster().createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            drawPanel(graphics, status, 10, 10);
            int helpHeight = panelHeight(graphics, help);
            drawPanel(graphics, help, 10, canvas.getRaster().getHeight() - 10 - helpHeight);
        } finally {
            graphics.dispose();
        }
    }

    private int panelHeight(Graphics2D graphics, String[] lines) {
        return lines.length * graphics.getFontMetrics().getHeight() + 2 * PANEL_PADDING;
    }
    private void drawPanel(Graphics2D graphics, String[] lines, int x, int y) {
        int lineHeight = graphics.getFontMetrics().getHeight();
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, graphics.getFontMetrics().stringWidth(line));
        }
        graphics.setColor(new Color(0, 0, 0, 140));
        graphics.fillRoundRect(x, y, width + 2 * PANEL_PADDING, panelHeight(graphics, lines), 8, 8);
        graphics.setColor(new Color(0xE0E0E0));
        int baseline = y + PANEL_PADDING + graphics.getFontMetrics().getAscent();
        for (String line : lines) {
            graphics.drawString(line, x + PANEL_PADDING, baseline);
            baseline += lineHeight;
        }
    }
    private void resetScene() {
        toolbar.getAxesCheckBox().setSelected(true);
        for (SceneItem item : items) {
            item.reset();
        }
        guidesOption.setSelected(false);
        toolbar.getPrecisionSlider().setValue(Toolbar.DEFAULT_PRECISION);
        selected = null;
        animated.clear();
        animationTimer.stop();
        meshRenderer.setStrictClipping(true);
        cameraController.reset();
        render();
    }

}
