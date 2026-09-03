package visualization;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Visual Top-Level Compiler Flow Pipeline Banner.
 * INPUT -> LEXER -> TOKENS -> PARSERS (RD, LL1, OP, SLR) -> RESULT.
 */
public class PipelinePanel extends JPanel {
    private final JLabel[] stageBoxes;

    public PipelinePanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(6, 12, 6, 12)
        ));

        String[] stages = {"INPUT", "LEXER", "TOKENS", "RECURSIVE DESCENT", "LL(1)", "OPERATOR PREC.", "SLR(1)", "RESULT"};
        stageBoxes = new JLabel[stages.length];

        for (int i = 0; i < stages.length; i++) {
            stageBoxes[i] = new JLabel(stages[i], SwingConstants.CENTER);
            stageBoxes[i].setOpaque(true);
            stageBoxes[i].setBackground(new Color(241, 245, 249));
            stageBoxes[i].setForeground(new Color(71, 85, 105));
            stageBoxes[i].setFont(new Font("Segoe UI", Font.BOLD, 11));
            stageBoxes[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                    new EmptyBorder(5, 10, 5, 10)
            ));

            add(stageBoxes[i]);

            if (i < stages.length - 1) {
                JLabel arrow = new JLabel("->");
                arrow.setFont(new Font("Segoe UI", Font.BOLD, 12));
                arrow.setForeground(new Color(148, 163, 184));
                add(arrow);
            }
        }
    }

    public void updateData(AnalysisResult result) {
        if (result == null) {
            resetPipeline();
            return;
        }

        // Highlight active status
        setStageActive(0, true); // INPUT
        setStageActive(1, result.getTokens() != null); // LEXER
        setStageActive(2, result.getTokens() != null && !result.getTokens().isEmpty()); // TOKENS
        setStageActive(3, result.isRdSuccess()); // RD
        setStageActive(4, result.isLl1Success()); // LL1
        setStageActive(5, result.isOpSuccess()); // OP
        setStageActive(6, result.isSlrSuccess()); // SLR
        setStageActive(7, result.isOverallSuccess()); // RESULT
    }

    private void setStageActive(int index, boolean active) {
        if (index < 0 || index >= stageBoxes.length) return;
        if (active) {
            stageBoxes[index].setBackground(new Color(240, 253, 244));
            stageBoxes[index].setForeground(new Color(22, 101, 52));
            stageBoxes[index].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(34, 197, 94), 1),
                    new EmptyBorder(5, 10, 5, 10)
            ));
        } else {
            stageBoxes[index].setBackground(new Color(254, 242, 242));
            stageBoxes[index].setForeground(new Color(153, 27, 27));
            stageBoxes[index].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(239, 68, 68), 1),
                    new EmptyBorder(5, 10, 5, 10)
            ));
        }
    }

    private void resetPipeline() {
        for (JLabel stageBox : stageBoxes) {
            stageBox.setBackground(new Color(241, 245, 249));
            stageBox.setForeground(new Color(71, 85, 105));
            stageBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                    new EmptyBorder(5, 10, 5, 10)
            ));
        }
    }
}
