package visualization;

import grammar.GrammarSymbol;
import parser.SLRParser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Graphical LR(0) Automaton Visualizer Canvas showing states (I0..In), items,
 * and directed transition arrows with interactive clicking, zooming, and panning.
 */
public class SLRStatePanel extends JPanel {
    private List<SLRParser.ItemSet> itemSets;
    private final Map<Integer, Point> statePositions = new HashMap<>();
    private Integer selectedStateId = null;

    private double zoomFactor = 1.0;
    private int originX = 0;
    private int originY = 0;
    private Point mousePt;

    private final JPanel automatonCanvas;
    private final JTextArea inspectorText;

    public SLRStatePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));

        // Control Header
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controlBar.setBackground(Color.WHITE);
        controlBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        JLabel title = new JLabel("LR(0) CANONICAL AUTOMATON DIAGRAM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(30, 41, 59));
        controlBar.add(title);

        JButton zoomInBtn = new JButton("Zoom In (+)");
        JButton zoomOutBtn = new JButton("Zoom Out (-)");
        JButton resetBtn = new JButton("Reset View");

        styleButton(zoomInBtn);
        styleButton(zoomOutBtn);
        styleButton(resetBtn);

        controlBar.add(Box.createHorizontalStrut(15));
        controlBar.add(zoomInBtn);
        controlBar.add(zoomOutBtn);
        controlBar.add(resetBtn);

        add(controlBar, BorderLayout.NORTH);

        // Main Split Pane: Canvas on left, Inspector on right
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.75);
        splitPane.setBorder(null);

        // Automaton Canvas
        automatonCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (itemSets == null || itemSets.isEmpty()) {
                    g.setColor(new Color(148, 163, 184));
                    g.setFont(new Font("Segoe UI", Font.ITALIC, 16));
                    g.drawString("No LR(0) Automaton available. Click 'Analyze' on a valid expression.", 40, 50);
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.translate(originX + 40, originY + 40);
                g2.scale(zoomFactor, zoomFactor);

                drawAutomaton(g2);
                g2.dispose();
            }
        };
        automatonCanvas.setBackground(Color.WHITE);

        zoomInBtn.addActionListener(e -> {
            zoomFactor *= 1.15;
            automatonCanvas.repaint();
        });
        zoomOutBtn.addActionListener(e -> {
            zoomFactor /= 1.15;
            automatonCanvas.repaint();
        });
        resetBtn.addActionListener(e -> {
            zoomFactor = 1.0;
            originX = 0;
            originY = 0;
            automatonCanvas.repaint();
        });

        // Mouse Drag / Panning & Selection
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mousePt = e.getPoint();
                checkStateSelection(e.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (mousePt != null) {
                    int dx = e.getX() - mousePt.x;
                    int dy = e.getY() - mousePt.y;
                    originX += dx;
                    originY += dy;
                    mousePt = e.getPoint();
                    automatonCanvas.repaint();
                }
            }
        };

        automatonCanvas.addMouseListener(mouseHandler);
        automatonCanvas.addMouseMotionListener(mouseHandler);

        // Inspector Panel
        JPanel inspectorPanel = new JPanel(new BorderLayout(8, 8));
        inspectorPanel.setBackground(Color.WHITE);
        inspectorPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(226, 232, 240)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel inspTitle = new JLabel("State Inspector");
        inspTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        inspTitle.setForeground(new Color(30, 41, 59));
        inspectorPanel.add(inspTitle, BorderLayout.NORTH);

        inspectorText = new JTextArea();
        inspectorText.setEditable(false);
        inspectorText.setFont(new Font("Consolas", Font.PLAIN, 12));
        inspectorText.setBackground(new Color(248, 250, 252));
        inspectorText.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        inspectorText.setText("Click on any LR(0) state box in the canvas to inspect its items and outgoing transitions.");

        inspectorPanel.add(new JScrollPane(inspectorText), BorderLayout.CENTER);

        splitPane.setLeftComponent(automatonCanvas);
        splitPane.setRightComponent(inspectorPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(new Color(238, 242, 255));
        btn.setForeground(new Color(49, 46, 129));
        btn.setFocusPainted(false);
    }

    public void updateData(AnalysisResult result) {
        if (result != null && result.getSlrParser() != null) {
            this.itemSets = result.getSlrParser().getItemSets();
            calculateLayout();
        } else {
            this.itemSets = null;
            this.statePositions.clear();
        }
        this.selectedStateId = null;
        this.originX = 0;
        this.originY = 0;
        this.zoomFactor = 1.0;
        this.inspectorText.setText("Click on any LR(0) state box in the canvas to inspect its items and outgoing transitions.");
        automatonCanvas.repaint();
    }

    private void calculateLayout() {
        statePositions.clear();
        if (itemSets == null || itemSets.isEmpty()) return;

        int cols = 4;
        int boxW = 200;
        int boxH = 140;
        int gapX = 100;
        int gapY = 80;

        for (int i = 0; i < itemSets.size(); i++) {
            int row = i / cols;
            int col = i % cols;
            int x = col * (boxW + gapX) + 20;
            int y = row * (boxH + gapY) + 20;
            statePositions.put(itemSets.get(i).getId(), new Point(x, y));
        }
    }

    private void checkStateSelection(Point p) {
        if (itemSets == null) return;

        int boxW = 200;
        int boxH = 140;

        // Transform mouse point back to world coordinates
        double worldX = (p.x - originX - 40) / zoomFactor;
        double worldY = (p.y - originY - 40) / zoomFactor;

        for (SLRParser.ItemSet set : itemSets) {
            Point pos = statePositions.get(set.getId());
            if (pos != null) {
                if (worldX >= pos.x && worldX <= pos.x + boxW && worldY >= pos.y && worldY <= pos.y + boxH) {
                    selectedStateId = set.getId();
                    updateInspector(set);
                    automatonCanvas.repaint();
                    return;
                }
            }
        }
    }

    private void updateInspector(SLRParser.ItemSet set) {
        StringBuilder sb = new StringBuilder();
        sb.append("STATE I").append(set.getId()).append("\n");
        sb.append("===============================\n\n");
        sb.append("LR(0) ITEMS:\n");
        for (SLRParser.LR0Item item : set.getItems()) {
            sb.append("  • ").append(item).append("\n");
        }
        sb.append("\nOUTGOING SYMBOLS:\n");
        for (SLRParser.LR0Item item : set.getItems()) {
            GrammarSymbol next = item.getNextSymbol();
            if (next != null) {
                sb.append("  GOTO on '").append(next.getName()).append("'\n");
            }
        }
        inspectorText.setText(sb.toString());
        inspectorText.setCaretPosition(0);
    }

    private void drawAutomaton(Graphics2D g2) {
        if (itemSets == null) return;

        int boxW = 200;
        int boxH = 140;

        // Draw State Cards
        for (SLRParser.ItemSet set : itemSets) {
            Point pos = statePositions.get(set.getId());
            if (pos == null) continue;

            boolean isSelected = (selectedStateId != null && selectedStateId == set.getId());
            Color headerBg = isSelected ? new Color(79, 70, 229) : new Color(238, 242, 255);
            Color headerFg = isSelected ? Color.WHITE : new Color(49, 46, 129);
            Color borderCol = isSelected ? new Color(79, 70, 229) : new Color(203, 213, 225);

            // Shadow / Card Body
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(pos.x, pos.y, boxW, boxH, 12, 12);
            g2.setColor(borderCol);
            g2.setStroke(new BasicStroke(isSelected ? 2.5f : 1.2f));
            g2.drawRoundRect(pos.x, pos.y, boxW, boxH, 12, 12);

            // Header Box
            g2.setColor(headerBg);
            g2.fillRoundRect(pos.x, pos.y, boxW, 28, 12, 12);
            g2.fillRect(pos.x, pos.y + 14, boxW, 14); // Flatten bottom rounded corners

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(headerFg);
            g2.drawString("State I" + set.getId(), pos.x + 12, pos.y + 19);

            // Items inside box
            g2.setFont(new Font("Consolas", Font.PLAIN, 11));
            g2.setColor(new Color(30, 41, 59));
            int itemY = pos.y + 45;
            int count = 0;
            for (SLRParser.LR0Item item : set.getItems()) {
                if (count >= 5) {
                    g2.setColor(Color.GRAY);
                    g2.drawString("  ... (" + (set.getItems().size() - 5) + " more)", pos.x + 10, itemY);
                    break;
                }
                String str = item.toString();
                if (str.length() > 24) str = str.substring(0, 22) + "..";
                g2.drawString(" " + str, pos.x + 8, itemY);
                itemY += 18;
                count++;
            }
        }
    }
}
