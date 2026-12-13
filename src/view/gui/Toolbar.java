package view.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSlider;

import view.gui.icons.ShapesIcon;

public final class Toolbar extends JPanel {

    private static final Color DIVIDER = new Color(0x3A3E43);
    private static final Color BACKGROUND = new Color(0x25282C);

    private final Button resetButton;
    private final Button shapesButton;
    private final CheckBox arrowCheckBox;
    private final CheckBox axesCheckBox;
    private final CheckBox orthoCheckBox;
    private final JLabel precisionLabel;
    private final JSlider precisionSlider;

    public static final int MIN_PRECISION = 2;
    public static final int MAX_PRECISION = 200;
    public static final int DEFAULT_PRECISION = 100;
    private final JPopupMenu shapesPopup;
    private final JPanel shapeOptionsPanel = new JPanel();
    private final Map<String, CheckBox> shapeOptions = new LinkedHashMap<>();

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Toolbar() {
        super(new BorderLayout());
        setOpaque(true);
        setFocusable(true);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
            BorderFactory.createEmptyBorder(10, 6, 4, 6)
        ));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.setOpaque(false);

        shapesButton = new Button("Tvary  ▾", false);
        shapesButton.setOutlineVisible(false);
        shapesButton.setIcon(new ShapesIcon());
        shapesButton.setIconTextGap(7);
        shapesButton.setToolTipText("Vyberte žádný, jeden nebo více tvarů");
        JPanel shapesControl = new JPanel(new BorderLayout());
        shapesControl.setOpaque(false);
        shapesControl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 6));
        shapesControl.add(shapesButton, BorderLayout.CENTER);
        controls.add(shapesControl);

        arrowCheckBox = new CheckBox("Šipka");
        arrowCheckBox.setSelected(true);
        arrowCheckBox.setToolTipText("Zobrazit nebo skrýt šipku");

        axesCheckBox = new CheckBox("Osy");
        axesCheckBox.setFont(axesCheckBox.getFont().deriveFont(Font.BOLD, 12f));
        axesCheckBox.setToolTipText("Zobrazit souřadnicové osy");
        axesCheckBox.setSelected(true);
        controls.add(axesCheckBox);
        orthoCheckBox = new CheckBox("Ortogonální");
        orthoCheckBox.setFont(orthoCheckBox.getFont().deriveFont(Font.BOLD, 12f));
        orthoCheckBox.setToolTipText("Přepnout mezi perspektivní a ortogonální projekcí (P)");
        controls.add(orthoCheckBox);

        precisionLabel = new JLabel();
        precisionLabel.setForeground(Color.WHITE);
        precisionLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        precisionLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        precisionLabel.setText("Přesnost křivek: " + MAX_PRECISION);
        precisionLabel.setPreferredSize(precisionLabel.getPreferredSize());
        precisionSlider = new JSlider(MIN_PRECISION, MAX_PRECISION, DEFAULT_PRECISION);
        precisionSlider.setOpaque(false);
        precisionSlider.setFocusable(false);
        precisionSlider.setPreferredSize(new Dimension(140, 26));
        precisionSlider.setToolTipText("Počet úseček, ze kterých se skládají křivky");
        precisionSlider.addChangeListener(_ -> updatePrecisionLabel());
        updatePrecisionLabel();
        controls.add(precisionLabel);
        controls.add(precisionSlider);
        add(controls, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        resetButton = new Button("Reset");
        actions.setOpaque(false);
        actions.add(resetButton);
        add(actions, BorderLayout.EAST);

        shapesPopup = createShapesPopup();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private JPopupMenu createShapesPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(true);
        popup.setBackground(BACKGROUND);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DIVIDER),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = new JLabel("Zobrazované tvary");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);
        shapeOptionsPanel.setOpaque(false);
        shapeOptionsPanel.setLayout(new BoxLayout(shapeOptionsPanel, BoxLayout.Y_AXIS));
        contents.add(shapeOptionsPanel, BorderLayout.CENTER);
        contents.add(arrowCheckBox, BorderLayout.SOUTH);
        popup.add(contents);
        return popup;
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Setters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void registerShapeOption(String shapeName) {
        CheckBox option = new CheckBox(shapeName);
        shapeOptions.put(shapeName, option);
        shapeOptionsPanel.add(option);
        shapeOptionsPanel.revalidate();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Button getShapesButton() {
        return shapesButton;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public CheckBox getAxesCheckBox() {
        return axesCheckBox;
    }

    private void updatePrecisionLabel() {
        precisionLabel.setText("Přesnost křivek: " + precisionSlider.getValue());
    }
    public JSlider getPrecisionSlider() {
        return precisionSlider;
    }
    public CheckBox getOrthoCheckBox() {
        return orthoCheckBox;
    }
    public CheckBox getArrowCheckBox() {
        return arrowCheckBox;
    }

    public JPopupMenu getShapesPopup() {
        return shapesPopup;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferredSize = super.getPreferredSize();
        preferredSize.height = 56;
        return preferredSize;
    }

    public Map<String, CheckBox> getShapeOptions() {
        return Collections.unmodifiableMap(shapeOptions);
    }

}
