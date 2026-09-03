package visualization;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Bottom Status Bar & Visual Error Reporting Panel.
 */
public class StatusPanel extends JPanel {
    private final JLabel statusLabel;
    private final JLabel detailLabel;
    private final JButton errorLogBtn;

    private String currentErrorText = "";

    public StatusPanel() {
        setLayout(new BorderLayout(10, 5));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                new EmptyBorder(6, 12, 6, 12)
        ));

        statusLabel = new JLabel("STATUS: READY");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(new Color(71, 85, 105));

        detailLabel = new JLabel("Enter an expression and click 'Analyze' to begin compilation.");
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailLabel.setForeground(new Color(100, 116, 139));

        errorLogBtn = new JButton("View Error Log");
        errorLogBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        errorLogBtn.setBackground(new Color(254, 242, 242));
        errorLogBtn.setForeground(new Color(185, 28, 28));
        errorLogBtn.setFocusPainted(false);
        errorLogBtn.setVisible(false);

        errorLogBtn.addActionListener(e -> showErrorDialog());

        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftBox.setOpaque(false);
        leftBox.add(statusLabel);
        leftBox.add(detailLabel);

        add(leftBox, BorderLayout.WEST);
        add(errorLogBtn, BorderLayout.EAST);
    }

    public void updateData(AnalysisResult result) {
        if (result == null) {
            statusLabel.setText("STATUS: READY");
            statusLabel.setForeground(new Color(71, 85, 105));
            detailLabel.setText("Enter an expression and click 'Analyze' to begin compilation.");
            errorLogBtn.setVisible(false);
            currentErrorText = "";
            return;
        }

        if (result.isOverallSuccess()) {
            statusLabel.setText("STATUS: ✓ ACCEPTED");
            statusLabel.setForeground(new Color(22, 163, 74));
            detailLabel.setText("Expression successfully verified by RD, LL(1), Operator Precedence, and SLR(1) parsers!");
            errorLogBtn.setVisible(false);
            currentErrorText = "";
        } else {
            statusLabel.setText("STATUS: ✗ REJECTED");
            statusLabel.setForeground(new Color(220, 38, 38));
            detailLabel.setText("Syntax error detected during compilation.");
            errorLogBtn.setVisible(true);

            StringBuilder sb = new StringBuilder();
            sb.append("SYNTAX ERROR DETECTED:\n\n");
            if (!result.isRdSuccess() && result.getRdError() != null) {
                sb.append("Recursive Descent Error: ").append(result.getRdError()).append("\n");
            }
            if (!result.isLl1Success()) {
                sb.append("LL(1) Parser Error: Token mismatch or empty table cell M[A,a].\n");
            }
            if (!result.isOpSuccess()) {
                sb.append("Operator-Precedence Error: Invalid precedence relation or handle reduction error.\n");
            }
            if (!result.isSlrSuccess()) {
                sb.append("SLR(1) Parser Error: State transition error or invalid ACTION/GOTO entry.\n");
            }
            currentErrorText = sb.toString();
        }
    }

    private void showErrorDialog() {
        if (currentErrorText.isEmpty()) return;
        JTextArea area = new JTextArea(currentErrorText);
        area.setRows(10);
        area.setColumns(50);
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBackground(new Color(254, 242, 242));

        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Syntax Error Details", JOptionPane.ERROR_MESSAGE);
    }
}
