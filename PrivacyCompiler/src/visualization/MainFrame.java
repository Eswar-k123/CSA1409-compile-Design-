package visualization;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * Main Swing Desktop Application Window for Privacy Compiler Visualizer.
 * Integrates input controls, compiler pipeline banner, tabbed views, and status bar.
 */
public class MainFrame extends JFrame {
    public static final String DEFAULT_EXPRESSION =
            "PrivacyScore = (privacyBudget() * dataProtectionLevel()) + (noiseStrength() * clientTrust()) - exposureRisk() / communicationFrequency() + securityBonus()";

    private final JTextField inputField;
    private final JButton analyzeBtn;
    private final JButton resetBtn;
    private final JButton clearBtn;

    private final PipelinePanel pipelinePanel;
    private final StatusPanel statusPanel;

    private final DashboardPanel dashboardPanel;
    private final TokenPanel tokenPanel;
    private final ParseTreePanel parseTreePanel;
    private final LL1Panel ll1Panel;
    private final OperatorPrecedencePanel opPanel;
    private final SLRPanel slrPanel;
    private final FunctionPanel functionPanel;
    private final ComparisonPanel comparisonPanel;
    private final AboutPanel aboutPanel;

    private final JTabbedPane mainTabbedPane;

    public MainFrame() {
        setTitle("Privacy Compiler Visualizer - Lexical Analysis, LL(1), Precedence & SLR(1)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1350, 880);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        // Main Layout Container
        JPanel mainContainer = new JPanel(new BorderLayout(0, 0));
        mainContainer.setBackground(new Color(245, 247, 250));

        // 1. Top Input & Header Bar
        JPanel topHeader = new JPanel(new BorderLayout(10, 10));
        topHeader.setBackground(new Color(15, 23, 42)); // Dark slate header
        topHeader.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel("PRIVACY COMPILER VISUALIZER");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Interactive Compiler Design Suite • Lexical • RD • LL(1) • Precedence • SLR(1)");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        JPanel titleBox = new JPanel(new BorderLayout(2, 2));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel, BorderLayout.NORTH);
        titleBox.add(subtitleLabel, BorderLayout.SOUTH);

        topHeader.add(titleBox, BorderLayout.NORTH);

        // Input Controls Panel
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setOpaque(false);

        JLabel inputLabel = new JLabel("INPUT EXPRESSION:");
        inputLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        inputLabel.setForeground(new Color(226, 232, 240));
        inputPanel.add(inputLabel, BorderLayout.NORTH);

        inputField = new JTextField(DEFAULT_EXPRESSION);
        inputField.setFont(new Font("Consolas", Font.PLAIN, 13));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(99, 102, 241), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        inputPanel.add(inputField, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        analyzeBtn = new JButton("Analyze");
        resetBtn = new JButton("Reset");
        clearBtn = new JButton("Clear");

        styleMainButton(analyzeBtn, new Color(79, 70, 229), Color.WHITE);
        styleMainButton(resetBtn, new Color(71, 85, 105), Color.WHITE);
        styleMainButton(clearBtn, new Color(71, 85, 105), Color.WHITE);

        btnPanel.add(analyzeBtn);
        btnPanel.add(resetBtn);
        btnPanel.add(clearBtn);

        inputPanel.add(btnPanel, BorderLayout.EAST);

        topHeader.add(inputPanel, BorderLayout.SOUTH);

        mainContainer.add(topHeader, BorderLayout.NORTH);

        // 2. Center Content Container with Pipeline Bar + Tabbed Views
        JPanel centerContainer = new JPanel(new BorderLayout());

        pipelinePanel = new PipelinePanel();
        centerContainer.add(pipelinePanel, BorderLayout.NORTH);

        mainTabbedPane = new JTabbedPane();
        mainTabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        mainTabbedPane.setBackground(Color.WHITE);

        dashboardPanel = new DashboardPanel();
        tokenPanel = new TokenPanel();
        parseTreePanel = new ParseTreePanel();
        ll1Panel = new LL1Panel();
        opPanel = new OperatorPrecedencePanel();
        slrPanel = new SLRPanel();
        functionPanel = new FunctionPanel();
        comparisonPanel = new ComparisonPanel();
        aboutPanel = new AboutPanel();

        mainTabbedPane.addTab("Dashboard", dashboardPanel);
        mainTabbedPane.addTab("Tokens", tokenPanel);
        mainTabbedPane.addTab("Parse Tree", parseTreePanel);
        mainTabbedPane.addTab("LL(1)", ll1Panel);
        mainTabbedPane.addTab("Operator Precedence", opPanel);
        mainTabbedPane.addTab("SLR(1)", slrPanel);
        mainTabbedPane.addTab("Privacy Functions", functionPanel);
        mainTabbedPane.addTab("Comparison", comparisonPanel);
        mainTabbedPane.addTab("About", aboutPanel);

        centerContainer.add(mainTabbedPane, BorderLayout.CENTER);

        mainContainer.add(centerContainer, BorderLayout.CENTER);

        // 3. Bottom Status Bar
        statusPanel = new StatusPanel();
        mainContainer.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(mainContainer);

        // Setup Events
        setupEvents();

        // Perform Initial Trigger
        runAnalysis();
    }

    private void styleMainButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    private void setupEvents() {
        analyzeBtn.addActionListener(e -> runAnalysis());

        resetBtn.addActionListener(e -> {
            inputField.setText(DEFAULT_EXPRESSION);
            runAnalysis();
        });

        clearBtn.addActionListener(e -> {
            inputField.setText("");
            updateAllPanels(null);
        });

        inputField.addActionListener(e -> runAnalysis());
    }

    private void runAnalysis() {
        String expr = inputField.getText().trim();
        if (expr.isEmpty()) {
            updateAllPanels(null);
            return;
        }

        analyzeBtn.setEnabled(false);
        analyzeBtn.setText("Analyzing...");

        // Non-blocking SwingWorker execution
        SwingWorker<AnalysisResult, Void> worker = new SwingWorker<>() {
            @Override
            protected AnalysisResult doInBackground() {
                return new AnalysisResult(expr);
            }

            @Override
            protected void done() {
                try {
                    AnalysisResult result = get();
                    updateAllPanels(result);
                } catch (InterruptedException | ExecutionException ex) {
                    ex.printStackTrace();
                    updateAllPanels(null);
                } finally {
                    analyzeBtn.setEnabled(true);
                    analyzeBtn.setText("Analyze");
                }
            }
        };

        worker.execute();
    }

    private void updateAllPanels(AnalysisResult result) {
        dashboardPanel.updateData(result);
        tokenPanel.updateData(result);
        parseTreePanel.updateData(result);
        ll1Panel.updateData(result);
        opPanel.updateData(result);
        slrPanel.updateData(result);
        comparisonPanel.updateData(result);
        pipelinePanel.updateData(result);
        statusPanel.updateData(result);
    }
}
