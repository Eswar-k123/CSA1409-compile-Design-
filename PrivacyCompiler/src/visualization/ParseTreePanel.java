package visualization;

import tree.ParseTreeNode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Graphical Parse Tree Visualizer Canvas with Zooming and Panning capabilities.
 */
public class ParseTreePanel extends JPanel {
    private ParseTreeNode rootNode;
    private double zoomFactor = 1.0;
    private int originX = 0;
    private int originY = 0;
    private Point mousePt;

    private final JPanel treeCanvas;

    public ParseTreePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // Custom Paint Canvas initialized first
        treeCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (rootNode == null) {
                    g.setColor(new Color(148, 163, 184));
                    g.setFont(new Font("Segoe UI", Font.ITALIC, 16));
                    g.drawString("No parse tree available. Click 'Analyze' on a valid expression.", 50, 50);
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.translate(getWidth() / 2 + originX, 50 + originY);
                g2.scale(zoomFactor, zoomFactor);

                drawTree(g2, rootNode, 0, 0, getWidth() / 4);
                g2.dispose();
            }
        };
        treeCanvas.setBackground(Color.WHITE);

        // Control Bar
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlBar.setBackground(Color.WHITE);
        controlBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        JLabel title = new JLabel("PARSE TREE VISUALIZER (Recursive Descent Derivation)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(30, 41, 59));
        controlBar.add(title);

        JButton zoomInBtn = new JButton("Zoom In (+)");
        JButton zoomOutBtn = new JButton("Zoom Out (-)");
        JButton resetBtn = new JButton("Reset View");

        styleButton(zoomInBtn);
        styleButton(zoomOutBtn);
        styleButton(resetBtn);

        zoomInBtn.addActionListener(e -> {
            zoomFactor *= 1.15;
            treeCanvas.repaint();
        });
        zoomOutBtn.addActionListener(e -> {
            zoomFactor /= 1.15;
            treeCanvas.repaint();
        });
        resetBtn.addActionListener(e -> {
            zoomFactor = 1.0;
            originX = 0;
            originY = 0;
            treeCanvas.repaint();
        });

        controlBar.add(Box.createHorizontalStrut(20));
        controlBar.add(zoomInBtn);
        controlBar.add(zoomOutBtn);
        controlBar.add(resetBtn);

        add(controlBar, BorderLayout.NORTH);

        // Mouse Drag / Panning
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mousePt = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (mousePt != null) {
                    int dx = e.getX() - mousePt.x;
                    int dy = e.getY() - mousePt.y;
                    originX += dx;
                    originY += dy;
                    mousePt = e.getPoint();
                    treeCanvas.repaint();
                }
            }
        };

        treeCanvas.addMouseListener(mouseHandler);
        treeCanvas.addMouseMotionListener(mouseHandler);

        add(treeCanvas, BorderLayout.CENTER);
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(new Color(238, 242, 255));
        btn.setForeground(new Color(49, 46, 129));
        btn.setFocusPainted(false);
    }

    public void updateData(AnalysisResult result) {
        if (result != null && result.getParseTree() != null) {
            this.rootNode = result.getParseTree();
        } else {
            this.rootNode = null;
        }
        this.originX = 0;
        this.originY = 0;
        this.zoomFactor = 1.0;
        treeCanvas.repaint();
    }

    private void drawTree(Graphics2D g2, ParseTreeNode node, int x, int y, int xOffset) {
        List<ParseTreeNode> children = node.getChildren();
        int nodeWidth = 90;
        int nodeHeight = 34;

        if (!children.isEmpty()) {
            int numChildren = children.size();
            int startX = x - (xOffset * (numChildren - 1)) / 2;
            int childY = y + 70;

            for (int i = 0; i < numChildren; i++) {
                int childX = startX + i * xOffset;

                // Draw edge line
                g2.setColor(new Color(148, 163, 184));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawLine(x, y + nodeHeight / 2, childX, childY - nodeHeight / 2);

                drawTree(g2, children.get(i), childX, childY, Math.max(xOffset / 2, 45));
            }
        }

        // Draw node box
        int drawX = x - nodeWidth / 2;
        int drawY = y - nodeHeight / 2;

        boolean isTerminal = children.isEmpty();
        Color bg = isTerminal ? new Color(240, 253, 244) : new Color(238, 242, 255);
        Color borderCol = isTerminal ? new Color(34, 197, 94) : new Color(99, 102, 241);
        Color textCol = isTerminal ? new Color(22, 101, 52) : new Color(49, 46, 129);

        g2.setColor(bg);
        g2.fillRoundRect(drawX, drawY, nodeWidth, nodeHeight, 10, 10);
        g2.setColor(borderCol);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(drawX, drawY, nodeWidth, nodeHeight, 10, 10);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(textCol);

        String text = node.getLabel();
        if (node.getValue() != null && !node.getValue().isEmpty()) {
            text += "(" + node.getValue() + ")";
        }
        if (text.length() > 14) {
            text = text.substring(0, 12) + "..";
        }

        FontMetrics fm = g2.getFontMetrics();
        int textX = drawX + (nodeWidth - fm.stringWidth(text)) / 2;
        int textY = drawY + (nodeHeight + fm.getAscent()) / 2 - 3;
        g2.drawString(text, textX, textY);
    }
}
