package visualization;

import grammar.FirstFollow;
import grammar.Grammar;
import grammar.GrammarSymbol;
import grammar.Production;
import lexer.Token;
import parser.LL1Parser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * Visual LL(1) Predictive Parsing Panel featuring FIRST/FOLLOW JTables,
 * LL(1) Parsing Table M[A, a], and an Interactive Step-by-Step Parsing Trace Animator.
 */
public class LL1Panel extends JPanel {
    private final JTable firstFollowTable;
    private final DefaultTableModel firstFollowModel;

    private final JTable parsingTableUI;
    private final DefaultTableModel parsingTableModel;

    private final JTable traceTableUI;
    private final DefaultTableModel traceTableModel;

    private final JButton prevBtn, nextBtn, playBtn, pauseBtn, resetBtn;
    private final JSlider speedSlider;
    private Timer autoTimer;

    private final List<TraceStep> traceSteps;
    private int currentStepIdx = 0;

    private static class TraceStep {
        String stack;
        String input;
        String action;

        TraceStep(String stack, String input, String action) {
            this.stack = stack;
            this.input = input;
            this.action = action;
        }
    }

    public LL1Panel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(new Color(245, 247, 250));

        this.traceSteps = new ArrayList<>();

        JTabbedPane subTabbedPane = new JTabbedPane();
        subTabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Sub-Tab 1: FIRST & FOLLOW Sets
        firstFollowModel = new DefaultTableModel(new String[]{"Non-Terminal", "FIRST Set", "FOLLOW Set"}, 0);
        firstFollowTable = new JTable(firstFollowModel);
        styleTable(firstFollowTable);

        JPanel firstFollowPanel = new JPanel(new BorderLayout(10, 10));
        firstFollowPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        firstFollowPanel.add(new JScrollPane(firstFollowTable), BorderLayout.CENTER);
        subTabbedPane.addTab("FIRST & FOLLOW Sets", firstFollowPanel);

        // Sub-Tab 2: LL(1) Parsing Table M[A, a]
        parsingTableModel = new DefaultTableModel();
        parsingTableUI = new JTable(parsingTableModel);
        styleTable(parsingTableUI);

        JPanel parsingTablePanel = new JPanel(new BorderLayout(10, 10));
        parsingTablePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        parsingTablePanel.add(new JScrollPane(parsingTableUI), BorderLayout.CENTER);
        subTabbedPane.addTab("LL(1) Parsing Table M[A, a]", parsingTablePanel);

        // Sub-Tab 3: Step-by-Step Parsing Trace Animator
        JPanel tracePanel = new JPanel(new BorderLayout(10, 10));
        tracePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        traceTableModel = new DefaultTableModel(new String[]{"Step", "STACK", "INPUT STREAM", "PARSER ACTION"}, 0);
        traceTableUI = new JTable(traceTableModel);
        styleTable(traceTableUI);

        JPanel animControlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        animControlBar.setBackground(Color.WHITE);
        animControlBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        prevBtn = new JButton("<< Previous");
        nextBtn = new JButton("Next >>");
        playBtn = new JButton("> Play");
        pauseBtn = new JButton("|| Pause");
        resetBtn = new JButton("Reset");

        styleControlBtn(prevBtn);
        styleControlBtn(nextBtn);
        styleControlBtn(playBtn);
        styleControlBtn(pauseBtn);
        styleControlBtn(resetBtn);

        speedSlider = new JSlider(100, 1500, 500);
        speedSlider.setPreferredSize(new Dimension(120, 25));
        speedSlider.setBackground(Color.WHITE);

        animControlBar.add(prevBtn);
        animControlBar.add(nextBtn);
        animControlBar.add(playBtn);
        animControlBar.add(pauseBtn);
        animControlBar.add(resetBtn);
        animControlBar.add(new JLabel("Speed:"));
        animControlBar.add(speedSlider);

        tracePanel.add(animControlBar, BorderLayout.NORTH);
        tracePanel.add(new JScrollPane(traceTableUI), BorderLayout.CENTER);

        subTabbedPane.addTab("Step-by-Step Trace Animator", tracePanel);

        add(subTabbedPane, BorderLayout.CENTER);

        setupAnimationEvents();
    }

    private void styleControlBtn(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(new Color(238, 242, 255));
        btn.setForeground(new Color(49, 46, 129));
        btn.setFocusPainted(false);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(30, 41, 59));
        table.setGridColor(new Color(226, 232, 240));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
    }

    public void updateData(AnalysisResult result) {
        stopAutoPlay();
        firstFollowModel.setRowCount(0);
        parsingTableModel.setRowCount(0);
        parsingTableModel.setColumnCount(0);
        traceTableModel.setRowCount(0);
        traceSteps.clear();
        currentStepIdx = 0;

        if (result == null) return;

        LL1Parser parser = result.getLl1Parser();
        Grammar grammar = result.getLl1Grammar();

        if (parser == null || grammar == null) return;

        // 1. Populate FIRST & FOLLOW Sets Table
        FirstFollow ff = parser.getFirstFollow();
        for (GrammarSymbol nt : grammar.getNonTerminals()) {
            firstFollowModel.addRow(new Object[]{
                    nt.getName(),
                    ff.getFirst(nt).toString(),
                    ff.getFollow(nt).toString()
            });
        }

        // 2. Populate LL(1) Parsing Table M[A, a]
        List<GrammarSymbol> terminals = new ArrayList<>(grammar.getTerminals());
        terminals.add(GrammarSymbol.eof());

        parsingTableModel.addColumn("Non-Terminal");
        for (GrammarSymbol t : terminals) {
            parsingTableModel.addColumn(t.getName());
        }

        Map<GrammarSymbol, Map<GrammarSymbol, Production>> tableMap = parser.getParsingTable();
        for (GrammarSymbol nt : grammar.getNonTerminals()) {
            Object[] row = new Object[terminals.size() + 1];
            row[0] = nt.getName();
            for (int i = 0; i < terminals.size(); i++) {
                GrammarSymbol t = terminals.get(i);
                Production p = tableMap.get(nt).get(t);
                row[i + 1] = (p != null) ? p.toString() : "-";
            }
            parsingTableModel.addRow(row);
        }

        // 3. Generate Trace Steps for Animation
        generateTraceSteps(parser, result.getTokens());

        if (!traceSteps.isEmpty()) {
            updateTraceTableToStep(0);
        }
    }

    private void generateTraceSteps(LL1Parser parser, List<Token> tokens) {
        traceSteps.clear();
        if (tokens == null || tokens.isEmpty()) return;

        List<GrammarSymbol> inputSymbols = parser.mapTokensToSymbols(tokens);
        Stack<GrammarSymbol> stack = new Stack<>();
        stack.push(GrammarSymbol.eof());
        GrammarSymbol startSymbol = GrammarSymbol.nonTerminal("S");
        stack.push(startSymbol);

        int ip = 0;

        while (!stack.isEmpty()) {
            GrammarSymbol top = stack.peek();
            GrammarSymbol currentInput = inputSymbols.get(ip);

            String stackStr = formatStack(stack);
            String inputStr = formatInput(inputSymbols, ip);

            if (top.isTerminal() || top.isEpsilon() || top.getName().equals(GrammarSymbol.EOF_NAME)) {
                if (top.getName().equals(currentInput.getName())) {
                    traceSteps.add(new TraceStep(stackStr, inputStr, "Match " + currentInput.getName()));
                    stack.pop();
                    ip++;
                } else if (top.isEpsilon()) {
                    traceSteps.add(new TraceStep(stackStr, inputStr, "Pop ε"));
                    stack.pop();
                } else {
                    traceSteps.add(new TraceStep(stackStr, inputStr, "REJECTED: Mismatch"));
                    break;
                }
            } else if (top.isNonTerminal()) {
                Production prod = parser.getParsingTable().get(top).get(currentInput);
                if (prod != null) {
                    traceSteps.add(new TraceStep(stackStr, inputStr, "Apply " + prod));
                    stack.pop();
                    List<GrammarSymbol> body = prod.getBody();
                    if (!prod.isEpsilonProduction()) {
                        for (int i = body.size() - 1; i >= 0; i--) {
                            stack.push(body.get(i));
                        }
                    }
                } else {
                    traceSteps.add(new TraceStep(stackStr, inputStr, "REJECTED: M[" + top.getName() + ", " + currentInput.getName() + "] empty"));
                    break;
                }
            }

            if (top.getName().equals(GrammarSymbol.EOF_NAME) && currentInput.getName().equals(GrammarSymbol.EOF_NAME)) {
                traceSteps.add(new TraceStep("$", "$", "ACCEPT"));
                break;
            }
        }
    }

    private String formatStack(Stack<GrammarSymbol> stack) {
        List<GrammarSymbol> list = new ArrayList<>(stack);
        StringBuilder sb = new StringBuilder();
        for (GrammarSymbol s : list) sb.append(s.getName()).append(" ");
        return sb.toString().trim();
    }

    private String formatInput(List<GrammarSymbol> symbols, int ip) {
        StringBuilder sb = new StringBuilder();
        for (int i = ip; i < symbols.size(); i++) sb.append(symbols.get(i).getName()).append(" ");
        return sb.toString().trim();
    }

    private void setupAnimationEvents() {
        prevBtn.addActionListener(e -> {
            stopAutoPlay();
            if (currentStepIdx > 0) {
                currentStepIdx--;
                updateTraceTableToStep(currentStepIdx);
            }
        });

        nextBtn.addActionListener(e -> {
            stopAutoPlay();
            if (currentStepIdx < traceSteps.size() - 1) {
                currentStepIdx++;
                updateTraceTableToStep(currentStepIdx);
            }
        });

        resetBtn.addActionListener(e -> {
            stopAutoPlay();
            currentStepIdx = 0;
            updateTraceTableToStep(0);
        });

        playBtn.addActionListener(e -> startAutoPlay());
        pauseBtn.addActionListener(e -> stopAutoPlay());
    }

    private void startAutoPlay() {
        stopAutoPlay();
        int delay = speedSlider.getValue();
        autoTimer = new Timer(delay, e -> {
            if (currentStepIdx < traceSteps.size() - 1) {
                currentStepIdx++;
                updateTraceTableToStep(currentStepIdx);
            } else {
                stopAutoPlay();
            }
        });
        autoTimer.start();
    }

    private void stopAutoPlay() {
        if (autoTimer != null && autoTimer.isRunning()) {
            autoTimer.stop();
        }
    }

    private void updateTraceTableToStep(int stepIdx) {
        traceTableModel.setRowCount(0);
        for (int i = 0; i <= stepIdx && i < traceSteps.size(); i++) {
            TraceStep s = traceSteps.get(i);
            traceTableModel.addRow(new Object[]{i + 1, s.stack, s.input, s.action});
        }
        if (traceTableUI.getRowCount() > 0) {
            traceTableUI.scrollRectToVisible(traceTableUI.getCellRect(traceTableUI.getRowCount() - 1, 0, true));
        }
    }
}
