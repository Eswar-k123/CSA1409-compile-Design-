package visualization;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Visual Dashboard Panel featuring status cards for Lexical Analysis, Recursive Descent,
 * LL(1), Operator Precedence, and SLR(1) with visual green/red indicators and summary metrics.
 */
public class DashboardPanel extends JPanel {
    private final JLabel lexerStatusLabel;
    private final JLabel rdStatusLabel;
    private final JLabel ll1StatusLabel;
    private final JLabel opStatusLabel;
    private final JLabel slrStatusLabel;

    private final JLabel tokenCountVal;
    private final JLabel treeDepthVal;
    private final JLabel lrStatesVal;
    private final JLabel overallResultVal;

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        // Header Title
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("COMPILER PARSING DASHBOARD");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Real-time pipeline verification across Recursive Descent, LL(1), Operator-Precedence, and SLR(1) parsers.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 116, 139));

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Center Area: 5 Parser Cards Grid
        JPanel cardsGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        cardsGrid.setOpaque(false);

        lexerStatusLabel = createStatusValueLabel();
        rdStatusLabel = createStatusValueLabel();
        ll1StatusLabel = createStatusValueLabel();
        opStatusLabel = createStatusValueLabel();
        slrStatusLabel = createStatusValueLabel();

        cardsGrid.add(createCard("LEXICAL ANALYSIS", "Tokenization & Lexeme Scanning", lexerStatusLabel));
        cardsGrid.add(createCard("RECURSIVE DESCENT", "Top-Down Predictive Derivation", rdStatusLabel));
        cardsGrid.add(createCard("LL(1) PARSER", "Table-Driven Predictive Parsing M[A,a]", ll1StatusLabel));
        cardsGrid.add(createCard("OPERATOR PRECEDENCE", "Shift-Reduce Handle Reduction Matrix", opStatusLabel));
        cardsGrid.add(createCard("SLR(1) PARSER", "Canonical LR(0) Automaton & ACTION/GOTO", slrStatusLabel));

        // Overall Status Card
        overallResultVal = new JLabel("READY", SwingConstants.CENTER);
        overallResultVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        overallResultVal.setForeground(new Color(99, 102, 241));

        JPanel overallCard = createCard("OVERALL RESULT", "Combined Pipeline Status", overallResultVal);
        cardsGrid.add(overallCard);

        add(cardsGrid, BorderLayout.CENTER);

        // Metrics Summary Footer
        JPanel metricsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        metricsPanel.setOpaque(false);

        tokenCountVal = new JLabel("0", SwingConstants.CENTER);
        treeDepthVal = new JLabel("0", SwingConstants.CENTER);
        lrStatesVal = new JLabel("0", SwingConstants.CENTER);

        metricsPanel.add(createMetricBox("Total Tokens", tokenCountVal));
        metricsPanel.add(createMetricBox("Parse Tree Depth", treeDepthVal));
        metricsPanel.add(createMetricBox("LR(0) Canonical States", lrStatesVal));

        add(metricsPanel, BorderLayout.SOUTH);
    }

    private JLabel createStatusValueLabel() {
        JLabel label = new JLabel("[READY]", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(100, 116, 139));
        return label;
    }

    private JPanel createCard(String titleStr, String descStr, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleL = new JLabel(titleStr);
        titleL.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleL.setForeground(new Color(71, 85, 105));

        JLabel descL = new JLabel(descStr);
        descL.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descL.setForeground(new Color(148, 163, 184));

        JPanel topBox = new JPanel(new BorderLayout(2, 2));
        topBox.setOpaque(false);
        topBox.add(titleL, BorderLayout.NORTH);
        topBox.add(descL, BorderLayout.SOUTH);

        card.add(topBox, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createMetricBox(String labelStr, JLabel valLabel) {
        JPanel box = new JPanel(new BorderLayout(4, 4));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel l = new JLabel(labelStr, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(100, 116, 139));

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valLabel.setForeground(new Color(30, 41, 59));

        box.add(l, BorderLayout.NORTH);
        box.add(valLabel, BorderLayout.CENTER);

        return box;
    }

    public void updateData(AnalysisResult result) {
        if (result == null) {
            resetDashboard();
            return;
        }

        // Lexer Status
        boolean hasTokens = (result.getTokens() != null && !result.getTokens().isEmpty());
        setStatusLabel(lexerStatusLabel, hasTokens);

        // Recursive Descent Status
        setStatusLabel(rdStatusLabel, result.isRdSuccess());

        // LL(1) Status
        setStatusLabel(ll1StatusLabel, result.isLl1Success());

        // Operator Precedence Status
        setStatusLabel(opStatusLabel, result.isOpSuccess());

        // SLR(1) Status
        setStatusLabel(slrStatusLabel, result.isSlrSuccess());

        // Overall Status
        if (result.isOverallSuccess()) {
            overallResultVal.setText("✓ ACCEPTED");
            overallResultVal.setForeground(new Color(22, 163, 74));
        } else {
            overallResultVal.setText("✗ REJECTED");
            overallResultVal.setForeground(new Color(220, 38, 38));
        }

        // Metrics Summary
        tokenCountVal.setText(String.valueOf(result.getTokens() != null ? result.getTokens().size() : 0));

        if (result.getParseTree() != null) {
            treeDepthVal.setText(String.valueOf(result.getParseTree().getDepth()));
        } else {
            treeDepthVal.setText("0");
        }

        if (result.getSlrParser() != null && result.getSlrParser().getItemSets() != null) {
            lrStatesVal.setText(String.valueOf(result.getSlrParser().getItemSets().size()));
        } else {
            lrStatesVal.setText("0");
        }
    }

    private void setStatusLabel(JLabel label, boolean pass) {
        if (pass) {
            label.setText("✓ ACCEPTED");
            label.setForeground(new Color(22, 163, 74));
        } else {
            label.setText("✗ REJECTED");
            label.setForeground(new Color(220, 38, 38));
        }
    }

    private void resetDashboard() {
        lexerStatusLabel.setText("[READY]");
        lexerStatusLabel.setForeground(new Color(100, 116, 139));
        rdStatusLabel.setText("[READY]");
        rdStatusLabel.setForeground(new Color(100, 116, 139));
        ll1StatusLabel.setText("[READY]");
        ll1StatusLabel.setForeground(new Color(100, 116, 139));
        opStatusLabel.setText("[READY]");
        opStatusLabel.setForeground(new Color(100, 116, 139));
        slrStatusLabel.setText("[READY]");
        slrStatusLabel.setForeground(new Color(100, 116, 139));
        overallResultVal.setText("READY");
        overallResultVal.setForeground(new Color(99, 102, 241));
        tokenCountVal.setText("0");
        treeDepthVal.setText("0");
        lrStatesVal.setText("0");
    }
}
