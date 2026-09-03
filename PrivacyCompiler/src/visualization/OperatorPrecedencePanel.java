package visualization;

import lexer.Token;
import parser.OperatorPrecedenceParser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Visual Operator-Precedence Panel featuring Precedence Matrix JTable and
 * Shift-Reduce Trace Animator with Handle Reduction Highlighting.
 */
public class OperatorPrecedencePanel extends JPanel {
    private final JTable precedenceTableUI;
    private final DefaultTableModel precedenceTableModel;

    private final JTable traceTableUI;
    private final DefaultTableModel traceTableModel;

    private final JButton prevBtn, nextBtn, playBtn, pauseBtn, resetBtn;
    private final JSlider speedSlider;
    private Timer autoTimer;

    private final List<OpTraceStep> traceSteps;
    private int currentStepIdx = 0;

    private static class OpTraceStep {
        String stack;
        String input;
        String action;
        String handle;

        OpTraceStep(String stack, String input, String action, String handle) {
            this.stack = stack;
            this.input = input;
            this.action = action;
            this.handle = handle;
        }
    }

    public OperatorPrecedencePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(new Color(245, 247, 250));

        this.traceSteps = new ArrayList<>();

        JTabbedPane subTabbedPane = new JTabbedPane();
        subTabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Sub-Tab 1: Precedence Matrix Table
        String[] terminals = {"id", "num", "func()", "+", "-", "*", "/", "(", ")", "=", "$"};
        precedenceTableModel = new DefaultTableModel();
        precedenceTableModel.addColumn("T1 \\ T2");
        for (String t : terminals) {
            precedenceTableModel.addColumn(t);
        }

        precedenceTableUI = new JTable(precedenceTableModel);
        styleTable(precedenceTableUI);

        JPanel matrixPanel = new JPanel(new BorderLayout(10, 10));
        matrixPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        matrixPanel.add(new JScrollPane(precedenceTableUI), BorderLayout.CENTER);
        subTabbedPane.addTab("Precedence Matrix Table", matrixPanel);

        // Sub-Tab 2: Shift-Reduce Handle Reduction Animator
        JPanel tracePanel = new JPanel(new BorderLayout(10, 10));
        tracePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        traceTableModel = new DefaultTableModel(new String[]{"Step", "STACK", "INPUT STREAM", "ACTION / HANDLE REDUCTION"}, 0);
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

        subTabbedPane.addTab("Shift-Reduce Trace Animator", tracePanel);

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
        precedenceTableModel.setRowCount(0);
        traceTableModel.setRowCount(0);
        traceSteps.clear();
        currentStepIdx = 0;

        if (result == null) return;

        OperatorPrecedenceParser parser = result.getOpParser();
        if (parser == null) return;

        // 1. Populate Precedence Matrix
        String[] terminals = {"id", "num", "func()", "+", "-", "*", "/", "(", ")", "=", "$"};
        for (String t1 : terminals) {
            Object[] row = new Object[terminals.length + 1];
            row[0] = t1;
            for (int i = 0; i < terminals.length; i++) {
                char rel = parser.getRelation(t1, terminals[i]);
                row[i + 1] = (rel == ' ') ? "-" : String.valueOf(rel);
            }
            precedenceTableModel.addRow(row);
        }

        // 2. Generate Trace Steps
        generateOpTraceSteps(parser, result.getTokens());

        if (!traceSteps.isEmpty()) {
            updateTraceTableToStep(0);
        }
    }

    private void generateOpTraceSteps(OperatorPrecedenceParser parser, List<Token> tokens) {
        traceSteps.clear();
        if (tokens == null || tokens.isEmpty()) return;

        List<String> inputStream = mapTokensToTerminals(tokens);
        List<String> stack = new ArrayList<>();
        stack.add("$");
        int ip = 0;

        while (true) {
            String topTerm = getTopTerminal(stack);
            String currentInput = (ip < inputStream.size()) ? inputStream.get(ip) : "$";

            if (topTerm.equals("$") && currentInput.equals("$") && stack.size() == 2 && stack.get(1).equals("S")) {
                traceSteps.add(new OpTraceStep(formatStack(stack), "$", "ACCEPT", null));
                break;
            }

            char rel = parser.getRelation(topTerm, currentInput);

            if (rel == '<' || rel == '=') {
                String shifted = currentInput;
                stack.add(shifted);
                ip++;
                traceSteps.add(new OpTraceStep(formatStack(stack), formatInput(inputStream, ip), "Shift " + shifted, null));
            } else if (rel == '>') {
                int handleStart = findHandleStart(parser, stack);
                if (handleStart < 0) {
                    traceSteps.add(new OpTraceStep(formatStack(stack), formatInput(inputStream, ip), "REJECTED: Handle error", null));
                    break;
                }

                List<String> handleList = new ArrayList<>(stack.subList(handleStart, stack.size()));
                String handleStr = String.join(" ", handleList);

                String nonTerminal = handleStr.contains("=") ? "S" : "E";

                while (stack.size() > handleStart) {
                    stack.remove(stack.size() - 1);
                }
                stack.add(nonTerminal);

                traceSteps.add(new OpTraceStep(formatStack(stack), formatInput(inputStream, ip), "Reduce [" + handleStr + "] -> " + nonTerminal, handleStr));
            } else {
                traceSteps.add(new OpTraceStep(formatStack(stack), formatInput(inputStream, ip), "REJECTED: Syntax error", null));
                break;
            }
        }
    }

    private String getTopTerminal(List<String> stack) {
        for (int i = stack.size() - 1; i >= 0; i--) {
            String sym = stack.get(i);
            if (!sym.equals("E") && !sym.equals("S") && !sym.equals("T") && !sym.equals("F")) return sym;
        }
        return "$";
    }

    private int findHandleStart(OperatorPrecedenceParser parser, List<String> stack) {
        String currentTerm = null;
        for (int i = stack.size() - 1; i >= 0; i--) {
            String sym = stack.get(i);
            if (!sym.equals("E") && !sym.equals("S") && !sym.equals("T") && !sym.equals("F")) {
                if (currentTerm == null) {
                    currentTerm = sym;
                } else {
                    char r = parser.getRelation(sym, currentTerm);
                    if (r == '<') return i + 1;
                    currentTerm = sym;
                }
            }
        }
        return 1;
    }

    private List<String> mapTokensToTerminals(List<Token> tokens) {
        List<String> result = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            Token t = tokens.get(i);
            if (t.getType() == lexer.TokenType.IDENTIFIER) {
                result.add("id");
                i++;
            } else if (t.getType() == lexer.TokenType.NUMBER) {
                result.add("num");
                i++;
            } else if (t.getType() == lexer.TokenType.FUNCTION) {
                if (i + 2 < tokens.size() && tokens.get(i + 1).getType() == lexer.TokenType.LPAREN && tokens.get(i + 2).getType() == lexer.TokenType.RPAREN) {
                    result.add("func()");
                    i += 3;
                } else {
                    result.add("id");
                    i++;
                }
            } else if (t.getType() == lexer.TokenType.EOF) {
                result.add("$");
                i++;
            } else {
                result.add(t.getValue());
                i++;
            }
        }
        return result;
    }

    private String formatStack(List<String> stack) {
        return String.join(" ", stack);
    }

    private String formatInput(List<String> input, int ip) {
        StringBuilder sb = new StringBuilder();
        for (int i = ip; i < input.size(); i++) sb.append(input.get(i)).append(" ");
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
            OpTraceStep s = traceSteps.get(i);
            traceTableModel.addRow(new Object[]{i + 1, s.stack, s.input, s.action});
        }
        if (traceTableUI.getRowCount() > 0) {
            traceTableUI.scrollRectToVisible(traceTableUI.getCellRect(traceTableUI.getRowCount() - 1, 0, true));
        }
    }
}
