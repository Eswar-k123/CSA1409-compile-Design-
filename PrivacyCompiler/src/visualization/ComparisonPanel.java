package visualization;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Visual Parser Comparison Dashboard featuring 4 Parser Cards and a comparative matrix JTable.
 */
public class ComparisonPanel extends JPanel {
    private final JTable matrixTable;
    private final DefaultTableModel matrixModel;

    private final JLabel rdCardStatus;
    private final JLabel ll1CardStatus;
    private final JLabel opCardStatus;
    private final JLabel slrCardStatus;

    public ComparisonPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        // Header Title
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("PARSER COMPARISON MATRIX & ARCHITECTURAL SUMMARY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(30, 41, 59));

        headerPanel.add(title, BorderLayout.NORTH);
        add(headerPanel, BorderLayout.NORTH);

        // Top 4 Parser Cards
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 12, 12));
        cardsGrid.setOpaque(false);

        rdCardStatus = new JLabel("✓ PASS", SwingConstants.CENTER);
        ll1CardStatus = new JLabel("✓ PASS", SwingConstants.CENTER);
        opCardStatus = new JLabel("✓ PASS", SwingConstants.CENTER);
        slrCardStatus = new JLabel("✓ PASS", SwingConstants.CENTER);

        cardsGrid.add(createParserCard("Recursive Descent", "Top-Down Predictive", "O(N) Complexity", rdCardStatus));
        cardsGrid.add(createParserCard("LL(1) Parser", "Table-Driven LL(1)", "O(N) Complexity", ll1CardStatus));
        cardsGrid.add(createParserCard("Operator Precedence", "Shift-Reduce Matrix", "O(N) Complexity", opCardStatus));
        cardsGrid.add(createParserCard("SLR(1) Parser", "Canonical LR(0) Automaton", "O(N) Complexity", slrCardStatus));

        add(cardsGrid, BorderLayout.NORTH);

        // Comparison JTable Panel
        String[] columns = {"Feature", "Recursive Descent", "LL(1)", "Operator Precedence", "SLR(1)"};
        matrixModel = new DefaultTableModel(columns, 0);

        matrixTable = new JTable(matrixModel);
        matrixTable.setRowHeight(32);
        matrixTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        matrixTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        matrixTable.getTableHeader().setBackground(new Color(241, 245, 249));
        matrixTable.getTableHeader().setForeground(new Color(30, 41, 59));
        matrixTable.setGridColor(new Color(226, 232, 240));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        matrixTable.setDefaultRenderer(Object.class, centerRenderer);

        populateMatrixRows();

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        tablePanel.add(new JScrollPane(matrixTable), BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createParserCard(String name, String sub, String complexity, JLabel statusLabel) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleL = new JLabel(name);
        titleL.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleL.setForeground(new Color(30, 41, 59));

        JLabel subL = new JLabel(sub);
        subL.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subL.setForeground(new Color(100, 116, 139));

        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusLabel.setForeground(new Color(22, 163, 74));

        JLabel compL = new JLabel(complexity, SwingConstants.CENTER);
        compL.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        compL.setForeground(new Color(99, 102, 241));

        JPanel topBox = new JPanel(new BorderLayout(2, 2));
        topBox.setOpaque(false);
        topBox.add(titleL, BorderLayout.NORTH);
        topBox.add(subL, BorderLayout.SOUTH);

        card.add(topBox, BorderLayout.NORTH);
        card.add(statusLabel, BorderLayout.CENTER);
        card.add(compL, BorderLayout.SOUTH);

        return card;
    }

    private void populateMatrixRows() {
        matrixModel.addRow(new Object[]{"Top-Down / Bottom-Up", "Top-Down", "Top-Down", "Bottom-Up", "Bottom-Up"});
        matrixModel.addRow(new Object[]{"Stack Usage", "Call Stack", "Stack<Symbol>", "List/Stack<Symbol>", "Stack<State,Symbol>"});
        matrixModel.addRow(new Object[]{"Grammar Restrictions", "No Left Recursion", "LL(1) (No LR/Amb)", "Operator Grammar", "SLR(1) (No S/R, R/R)"});
        matrixModel.addRow(new Object[]{"FIRST / FOLLOW", "Implicit", "Explicit", "Not Required", "Explicit"});
        matrixModel.addRow(new Object[]{"Function Calls", "Supported", "Supported", "Supported (atomic)", "Supported"});
        matrixModel.addRow(new Object[]{"Arithmetic Expressions", "Supported", "Supported", "Supported", "Supported"});
        matrixModel.addRow(new Object[]{"Parentheses", "Supported", "Supported", "Supported", "Supported"});
        matrixModel.addRow(new Object[]{"Parse Tree Representation", "Explicit Tree", "Derivation Tree", "Reduction History", "Syntax Tree"});
        matrixModel.addRow(new Object[]{"Error Handling", "Method exceptions", "Table gaps", "Relation gaps", "Error entries"});
        matrixModel.addRow(new Object[]{"Extensibility", "High (Add method)", "High (Regenerate)", "Medium (Add rels)", "High (Regenerate)"});
        matrixModel.addRow(new Object[]{"Implementation Complexity", "Low", "Medium", "Medium", "High"});
    }

    public void updateData(AnalysisResult result) {
        if (result == null) return;
        updateCardStatus(rdCardStatus, result.isRdSuccess());
        updateCardStatus(ll1CardStatus, result.isLl1Success());
        updateCardStatus(opCardStatus, result.isOpSuccess());
        updateCardStatus(slrCardStatus, result.isSlrSuccess());
    }

    private void updateCardStatus(JLabel label, boolean pass) {
        if (pass) {
            label.setText("✓ PASS");
            label.setForeground(new Color(22, 163, 74));
        } else {
            label.setText("✗ FAIL");
            label.setForeground(new Color(220, 38, 38));
        }
    }
}
