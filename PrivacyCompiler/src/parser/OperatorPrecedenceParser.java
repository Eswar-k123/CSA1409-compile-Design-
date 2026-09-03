package parser;

import lexer.Token;
import lexer.TokenType;

import java.util.*;

/**
 * Operator-Precedence Parser with handle detection and handle merging.
 */
public class OperatorPrecedenceParser {
    private static final String[] TERMINALS = {
        "id", "num", "func()", "+", "-", "*", "/", "(", ")", "=", "$"
    };

    private final Map<String, Map<String, Character>> precedenceTable;

    public OperatorPrecedenceParser() {
        this.precedenceTable = new LinkedHashMap<>();
        buildPrecedenceTable();
    }

    private void buildPrecedenceTable() {
        for (String t1 : TERMINALS) {
            precedenceTable.put(t1, new LinkedHashMap<>());
        }

        String[] operands = {"id", "num", "func()"};
        String[] ops = {"+", "-", "*", "/"};

        // Operands: id, num, func()
        for (String opnd : operands) {
            for (String op : ops) setRel(opnd, op, '>');
            setRel(opnd, ")", '>');
            setRel(opnd, "$", '>');
            setRel(opnd, "=", '>'); // Operand before = (LHS ID = E)
            setRel(opnd, "id", ' ');
            setRel(opnd, "num", ' ');
            setRel(opnd, "func()", ' ');
            setRel(opnd, "(", ' ');
        }

        // Operators +, -, *, /
        for (String op : ops) {
            for (String opnd : operands) setRel(op, opnd, '<');
            setRel(op, "(", '<');
            setRel(op, ")", '>');
            setRel(op, "$", '>');
            setRel(op, "=", '>');
        }

        // Arithmetic Priorities
        // +, - vs +, - (Left associative)
        setRel("+", "+", '>'); setRel("+", "-", '>');
        setRel("-", "+", '>'); setRel("-", "-", '>');

        // *, / vs *, / (Left associative)
        setRel("*", "*", '>'); setRel("*", "/", '>');
        setRel("/", "*", '>'); setRel("/", "/", '>');

        // *, / vs +, -
        setRel("*", "+", '>'); setRel("*", "-", '>');
        setRel("/", "+", '>'); setRel("/", "-", '>');
        setRel("+", "*", '<'); setRel("+", "/", '<');
        setRel("-", "*", '<'); setRel("-", "/", '<');

        // Parentheses ( )
        setRel("(", "(", '<'); setRel("(", "id", '<'); setRel("(", "num", '<'); setRel("(", "func()", '<');
        setRel("(", "+", '<'); setRel("(", "-", '<'); setRel("(", "*", '<'); setRel("(", "/", '<');
        setRel("(", ")", '=');
        setRel("(", "$", ' '); setRel("(", "=", ' ');

        setRel(")", "+", '>'); setRel(")", "-", '>'); setRel(")", "*", '>'); setRel(")", "/", '>');
        setRel(")", ")", '>'); setRel(")", "$", '>'); setRel(")", "=", '>');

        // Assignment =
        setRel("=", "id", '<'); setRel("=", "num", '<'); setRel("=", "func()", '<');
        setRel("=", "(", '<');
        setRel("=", "+", '<'); setRel("=", "-", '<'); setRel("=", "*", '<'); setRel("=", "/", '<');
        setRel("=", "$", '>');
        setRel("=", ")", ' ');

        // End marker $
        setRel("$", "id", '<'); setRel("$", "num", '<'); setRel("$", "func()", '<');
        setRel("$", "(", '<'); setRel("$", "=", '<');
        setRel("$", "+", '<'); setRel("$", "-", '<'); setRel("$", "*", '<'); setRel("$", "/", '<');
        setRel("$", "$", ' '); setRel("$", ")", ' ');
    }

    private void setRel(String t1, String t2, char rel) {
        precedenceTable.get(t1).put(t2, rel);
    }

    public Character getRelation(String t1, String t2) {
        if (!precedenceTable.containsKey(t1)) return ' ';
        return precedenceTable.get(t1).getOrDefault(t2, ' ');
    }

    public void printPrecedenceTable() {
        System.out.println("\n============================================================");
        System.out.println("OPERATOR-PRECEDENCE TABLE");
        System.out.println("============================================================");
        System.out.printf("%-10s", "T1 \\ T2");
        for (String t : TERMINALS) {
            System.out.printf("%-8s", t);
        }
        System.out.println();
        System.out.println("-".repeat(10 + TERMINALS.length * 8));

        for (String t1 : TERMINALS) {
            System.out.printf("%-10s", t1);
            for (String t2 : TERMINALS) {
                char rel = getRelation(t1, t2);
                System.out.printf("%-8s", (rel == ' ') ? "-" : String.valueOf(rel));
            }
            System.out.println();
        }
    }

    public boolean parse(List<Token> tokenList, boolean printTrace) {
        List<String> inputStream = mapTokensToTerminals(tokenList);

        List<String> stack = new ArrayList<>();
        stack.add("$");

        int ip = 0;

        if (printTrace) {
            System.out.println("\n============================================================");
            System.out.println("OPERATOR-PRECEDENCE PARSING TRACE");
            System.out.println("============================================================");
            System.out.printf("%-35s %-35s %-30s%n", "STACK", "INPUT", "ACTION");
            System.out.println("----------------------------------------------------------------------------------------------------");
        }

        while (true) {
            String topTerm = getTopTerminal(stack);
            String currentInput = (ip < inputStream.size()) ? inputStream.get(ip) : "$";

            if (topTerm.equals("$") && currentInput.equals("$") && stack.size() == 2 && stack.get(1).equals("S")) {
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", formatStack(stack), "$", "ACCEPT");
                    System.out.println("----------------------------------------------------------------------------------------------------");
                    System.out.println("OPERATOR-PRECEDENCE RESULT: ACCEPTED");
                }
                return true;
            }

            char rel = getRelation(topTerm, currentInput);

            if (rel == '<' || rel == '=') {
                // SHIFT
                String shifted = currentInput;
                stack.add(shifted);
                ip++;
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", formatStack(stack), formatInput(inputStream, ip), "Shift " + shifted);
                }
            } else if (rel == '>') {
                // REDUCE: Find handle
                int handleStart = findHandleStart(stack);
                if (handleStart < 0) {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", formatStack(stack), formatInput(inputStream, ip), "REJECTED: Handle detection failed");
                        System.out.println("----------------------------------------------------------------------------------------------------");
                        System.out.println("OPERATOR-PRECEDENCE RESULT: REJECTED");
                    }
                    return false;
                }

                List<String> handleList = new ArrayList<>(stack.subList(handleStart, stack.size()));
                String handleStr = String.join(" ", handleList);

                // Validate handle pattern
                if (!isValidHandlePattern(handleList)) {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", formatStack(stack), formatInput(inputStream, ip), "REJECTED: Invalid handle pattern [" + handleStr + "]");
                        System.out.println("----------------------------------------------------------------------------------------------------");
                        System.out.println("OPERATOR-PRECEDENCE RESULT: REJECTED");
                    }
                    return false;
                }

                // Determine reduction non-terminal
                String nonTerminal = "E";
                if (handleStr.contains("=")) {
                    nonTerminal = "S";
                }

                // Remove entire handle (merging adjacent non-terminals into single non-terminal)
                while (stack.size() > handleStart) {
                    stack.remove(stack.size() - 1);
                }
                stack.add(nonTerminal);

                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", formatStack(stack), formatInput(inputStream, ip), "Reduce handle [" + handleStr + "] -> " + nonTerminal);
                }
            } else {
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", formatStack(stack), formatInput(inputStream, ip), "REJECTED: Syntax error between " + topTerm + " and " + currentInput);
                    System.out.println("----------------------------------------------------------------------------------------------------");
                    System.out.println("OPERATOR-PRECEDENCE RESULT: REJECTED");
                }
                return false;
            }
        }
    }

    private boolean isValidHandlePattern(List<String> handle) {
        if (handle.isEmpty()) return false;
        String first = handle.get(0);
        String last = handle.get(handle.size() - 1);

        // Operands
        if (handle.size() == 1) {
            return first.equals("id") || first.equals("num") || first.equals("func()") || first.equals("E");
        }

        // Parentheses ( E )
        if (handle.size() == 3 && first.equals("(") && last.equals(")")) {
            return handle.get(1).equals("E") || handle.get(1).equals("id") || handle.get(1).equals("num") || handle.get(1).equals("func()");
        }

        // Binary operations: E op E
        if (handle.size() == 3 && (first.equals("E") || isOperand(first)) && (last.equals("E") || isOperand(last))) {
            String op = handle.get(1);
            return op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/") || op.equals("=");
        }

        return false;
    }

    private boolean isOperand(String s) {
        return s.equals("id") || s.equals("num") || s.equals("func()");
    }

    private String getTopTerminal(List<String> stack) {
        for (int i = stack.size() - 1; i >= 0; i--) {
            String sym = stack.get(i);
            if (!sym.equals("E") && !sym.equals("S") && !sym.equals("T") && !sym.equals("F")) {
                return sym;
            }
        }
        return "$";
    }

    private int findHandleStart(List<String> stack) {
        String currentTerm = null;
        for (int i = stack.size() - 1; i >= 0; i--) {
            String sym = stack.get(i);
            if (!sym.equals("E") && !sym.equals("S") && !sym.equals("T") && !sym.equals("F")) {
                if (currentTerm == null) {
                    currentTerm = sym;
                } else {
                    char r = getRelation(sym, currentTerm);
                    if (r == '<') {
                        return i + 1;
                    }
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
            if (t.getType() == TokenType.IDENTIFIER) {
                result.add("id");
                i++;
            } else if (t.getType() == TokenType.NUMBER) {
                result.add("num");
                i++;
            } else if (t.getType() == TokenType.FUNCTION) {
                // Strictly check if followed by BOTH LPAREN AND RPAREN
                if (i + 2 < tokens.size() &&
                    tokens.get(i + 1).getType() == TokenType.LPAREN &&
                    tokens.get(i + 2).getType() == TokenType.RPAREN) {
                    result.add("func()");
                    i += 3;
                } else {
                    result.add("id");
                    i++;
                }
            } else if (t.getType() == TokenType.EOF) {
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
        for (int i = ip; i < input.size(); i++) {
            sb.append(input.get(i)).append(" ");
        }
        return sb.toString().trim();
    }
}
