package visualization;

import lexer.Token;
import lexer.TokenType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Visual Token Stream and Lexical Analysis Flow Panel.
 */
public class TokenPanel extends JPanel {
    private final JPanel tokenCardsContainer;
    private final JLabel countLabel;

    public TokenPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        // Header: Lexical Analysis Flow Diagram
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("LEXICAL ANALYSIS FLOW & TOKEN STREAM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(30, 41, 59));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel flowDiagram = createFlowDiagram();
        topPanel.add(flowDiagram, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Tokens Section
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);

        countLabel = new JLabel("Token Count: 0");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        countLabel.setForeground(new Color(71, 85, 105));
        centerPanel.add(countLabel, BorderLayout.NORTH);

        tokenCardsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        tokenCardsContainer.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(tokenCardsContainer);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createFlowDiagram() {
        JPanel flow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        flow.setBackground(Color.WHITE);
        flow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] stages = {"Source Code", "Character Scanning", "Tokenization", "Token Stream", "Parser"};
        for (int i = 0; i < stages.length; i++) {
            JLabel stageBox = new JLabel(stages[i], SwingConstants.CENTER);
            stageBox.setOpaque(true);
            stageBox.setBackground(new Color(238, 242, 255));
            stageBox.setForeground(new Color(49, 46, 129));
            stageBox.setFont(new Font("Segoe UI", Font.BOLD, 12));
            stageBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(99, 102, 241), 1),
                    new EmptyBorder(8, 14, 8, 14)
            ));
            flow.add(stageBox);

            if (i < stages.length - 1) {
                JLabel arrow = new JLabel("→", SwingConstants.CENTER);
                arrow.setFont(new Font("Segoe UI", Font.BOLD, 16));
                arrow.setForeground(new Color(99, 102, 241));
                flow.add(arrow);
            }
        }
        return flow;
    }

    public void updateData(AnalysisResult result) {
        tokenCardsContainer.removeAll();
        if (result == null || result.getTokens() == null) {
            countLabel.setText("Token Count: 0");
            tokenCardsContainer.revalidate();
            tokenCardsContainer.repaint();
            return;
        }

        List<Token> tokens = result.getTokens();
        countLabel.setText("Token Stream (" + tokens.size() + " tokens generated):");

        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            tokenCardsContainer.add(createTokenCard(i, t));
        }

        tokenCardsContainer.revalidate();
        tokenCardsContainer.repaint();
    }

    private JPanel createTokenCard(int index, Token token) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setPreferredSize(new Dimension(145, 90));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        Color bg;
        Color textCol;
        if (token.getType() == TokenType.FUNCTION) {
            bg = new Color(240, 253, 244);
            textCol = new Color(22, 101, 52);
        } else if (token.getType() == TokenType.IDENTIFIER) {
            bg = new Color(239, 246, 255);
            textCol = new Color(30, 64, 175);
        } else if (token.getType() == TokenType.NUMBER) {
            bg = new Color(254, 243, 199);
            textCol = new Color(146, 64, 14);
        } else if (token.getType() == TokenType.EOF) {
            bg = new Color(241, 245, 249);
            textCol = new Color(71, 85, 105);
        } else {
            bg = new Color(245, 243, 255);
            textCol = new Color(107, 33, 168);
        }

        card.setBackground(bg);

        JLabel lexemeLabel = new JLabel(token.getValue() != null ? token.getValue() : "", SwingConstants.CENTER);
        lexemeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lexemeLabel.setForeground(textCol);

        JLabel typeLabel = new JLabel(token.getType().name(), SwingConstants.CENTER);
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        typeLabel.setForeground(textCol.darker());

        JLabel posLabel = new JLabel("Index: " + index + " | Col: " + token.getColumn(), SwingConstants.CENTER);
        posLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        posLabel.setForeground(Color.GRAY);

        card.add(lexemeLabel, BorderLayout.NORTH);
        card.add(typeLabel, BorderLayout.CENTER);
        card.add(posLabel, BorderLayout.SOUTH);

        return card;
    }
}
