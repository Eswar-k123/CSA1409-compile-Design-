package visualization;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * About Panel displaying project details, academic context, and compiler features.
 */
public class AboutPanel extends JPanel {

    public AboutPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(Color.WHITE);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel title = new JLabel("PRIVACY COMPILER VISUALIZER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(30, 41, 59));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Compiler Design Laboratory Project • Interactive Swing GUI");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(99, 102, 241));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(20));

        JTextArea infoText = new JTextArea();
        infoText.setEditable(false);
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoText.setForeground(new Color(51, 65, 85));
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);
        infoText.setBackground(new Color(248, 250, 252));
        infoText.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        infoText.setText(
                "KEY DEMONSTRATED FEATURES:\n\n" +
                "• Lexical Analysis & Token Stream Scanning\n" +
                "• Recursive Descent Parsing & Tree Derivation\n" +
                "• LL(1) Predictive Parsing, FIRST & FOLLOW Sets, Parsing Table M[A,a]\n" +
                "• Operator-Precedence Matrix & Shift-Reduce Handle Reduction\n" +
                "• SLR(1) Parsing, LR(0) Canonical Automaton Diagram, ACTION & GOTO Tables\n" +
                "• Support for 11 Differential Privacy & Security Functions\n" +
                "• Architectural Parser Matrix Comparison & Step-by-Step Animation Traces\n\n" +
                "DEVELOPED FOR:\n" +
                "Compiler Design Laboratory Demonstration, Project Viva, and Academic Evaluation."
        );
        infoText.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(infoText);
        add(content, BorderLayout.NORTH);
    }
}
