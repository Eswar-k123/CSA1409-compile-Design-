package visualization;

import lexer.PrivacyFunctionRegistry;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Visual Panel displaying all 11 Privacy Functions as interactive cards.
 * Clicking a card displays its Syntax, Token Type, Grammar Rule, and Purpose.
 */
public class FunctionPanel extends JPanel {
    private static class FunctionInfo {
        String name;
        String syntax;
        String tokenType;
        String grammarRule;
        String description;

        FunctionInfo(String name, String syntax, String tokenType, String grammarRule, String description) {
            this.name = name;
            this.syntax = syntax;
            this.tokenType = tokenType;
            this.grammarRule = grammarRule;
            this.description = description;
        }
    }

    private final Map<String, FunctionInfo> functionMap = new HashMap<>();
    private final JTextArea detailText;
    private JPanel selectedCard = null;

    public FunctionPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        initializeFunctionData();

        // Header Title
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("SUPPORTED PRIVACY FUNCTIONS (11 Built-in Functions)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Click on any privacy function card below to inspect its syntax, grammar rule, and purpose.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 116, 139));

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Center Split Pane: Grid of cards on left, Inspector on right
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.65);
        splitPane.setBorder(null);

        // Grid of 11 Cards
        JPanel cardsGrid = new JPanel(new GridLayout(4, 3, 12, 12));
        cardsGrid.setBackground(Color.WHITE);
        cardsGrid.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] funcList = {
                "privacyBudget", "addNoise", "secureAggregate", "dataProtectionLevel",
                "noiseStrength", "clientTrust", "exposureRisk", "communicationFrequency",
                "securityBonus", "privacyRisk", "anonymizeData"
        };

        for (String fn : funcList) {
            cardsGrid.add(createFunctionCard(fn));
        }

        JScrollPane scrollCards = new JScrollPane(cardsGrid);
        scrollCards.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        // Detail Inspector Box
        JPanel detailPanel = new JPanel(new BorderLayout(8, 8));
        detailPanel.setBackground(Color.WHITE);
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel detailTitle = new JLabel("Function Specification Inspector");
        detailTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailTitle.setForeground(new Color(30, 41, 59));
        detailPanel.add(detailTitle, BorderLayout.NORTH);

        detailText = new JTextArea();
        detailText.setEditable(false);
        detailText.setFont(new Font("Consolas", Font.PLAIN, 12));
        detailText.setBackground(new Color(248, 250, 252));
        detailText.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        detailText.setText("Click on any privacy function card on the left to view details.");

        detailPanel.add(new JScrollPane(detailText), BorderLayout.CENTER);

        splitPane.setLeftComponent(scrollCards);
        splitPane.setRightComponent(detailPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void initializeFunctionData() {
        functionMap.put("privacyBudget", new FunctionInfo("privacyBudget()", "privacyBudget()", "FUNCTION", "F -> FUNC ( )", "Represents the total epsilon/delta Differential Privacy Budget allocation."));
        functionMap.put("addNoise", new FunctionInfo("addNoise()", "addNoise()", "FUNCTION", "F -> FUNC ( )", "Applies Laplacian or Gaussian noise addition mechanism to query results."));
        functionMap.put("secureAggregate", new FunctionInfo("secureAggregate()", "secureAggregate()", "FUNCTION", "F -> FUNC ( )", "Performs cryptographic secure multiparty aggregation across client nodes."));
        functionMap.put("dataProtectionLevel", new FunctionInfo("dataProtectionLevel()", "dataProtectionLevel()", "FUNCTION", "F -> FUNC ( )", "Retrieves system data protection metric rating (1..10 scale)."));
        functionMap.put("noiseStrength", new FunctionInfo("noiseStrength()", "noiseStrength()", "FUNCTION", "F -> FUNC ( )", "Calculates magnitude parameter (sigma) of differential noise injection."));
        functionMap.put("clientTrust", new FunctionInfo("clientTrust()", "clientTrust()", "FUNCTION", "F -> FUNC ( )", "Evaluates trust score coefficient for client data contributors."));
        functionMap.put("exposureRisk", new FunctionInfo("exposureRisk()", "exposureRisk()", "FUNCTION", "F -> FUNC ( )", "Quantifies re-identification exposure vulnerability index."));
        functionMap.put("communicationFrequency", new FunctionInfo("communicationFrequency()", "communicationFrequency()", "FUNCTION", "F -> FUNC ( )", "Tracks round frequency rate for federated learning communications."));
        functionMap.put("securityBonus", new FunctionInfo("securityBonus()", "securityBonus()", "FUNCTION", "F -> FUNC ( )", "Awards multiplicative bonus factor for hardware enclave encryption."));
        functionMap.put("privacyRisk", new FunctionInfo("privacyRisk()", "privacyRisk()", "FUNCTION", "F -> FUNC ( )", "Measures privacy loss decay over iterative database queries."));
        functionMap.put("anonymizeData", new FunctionInfo("anonymizeData()", "anonymizeData()", "FUNCTION", "F -> FUNC ( )", "Executes k-anonymity and l-diversity generalization pass on dataset."));
    }

    private JPanel createFunctionCard(String fnName) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(new Color(240, 253, 244));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(187, 247, 208), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel nameLabel = new JLabel(fnName + "()", SwingConstants.CENTER);
        nameLabel.setFont(new Font("Consolas", Font.BOLD, 13));
        nameLabel.setForeground(new Color(22, 101, 52));

        JLabel typeLabel = new JLabel("FUNCTION", SwingConstants.CENTER);
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        typeLabel.setForeground(new Color(34, 197, 94));

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(typeLabel, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (selectedCard != null) {
                    selectedCard.setBackground(new Color(240, 253, 244));
                }
                selectedCard = card;
                card.setBackground(new Color(187, 247, 208));
                showFunctionDetails(fnName);
            }
        });

        return card;
    }

    private void showFunctionDetails(String fnName) {
        FunctionInfo info = functionMap.get(fnName);
        if (info == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("FUNCTION: ").append(info.name).append("\n");
        sb.append("=========================================\n\n");
        sb.append("Syntax:       ").append(info.syntax).append("\n");
        sb.append("Token Type:   ").append(info.tokenType).append("\n");
        sb.append("Grammar Rule: ").append(info.grammarRule).append("\n\n");
        sb.append("Purpose:\n").append(info.description).append("\n");

        detailText.setText(sb.toString());
        detailText.setCaretPosition(0);
    }
}
