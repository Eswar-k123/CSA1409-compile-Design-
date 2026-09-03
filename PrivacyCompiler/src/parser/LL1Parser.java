package parser;

import grammar.*;
import lexer.Token;
import lexer.TokenType;

import java.util.*;

/**
 * Table-Driven LL(1) Predictive Parser.
 */
public class LL1Parser {
    private final Grammar grammar;
    private final FirstFollow firstFollow;
    private final Map<GrammarSymbol, Map<GrammarSymbol, Production>> parsingTable;
    private final List<String> conflictReport;
    private boolean isLL1;

    public LL1Parser(Grammar grammar) {
        this.grammar = grammar;
        this.firstFollow = new FirstFollow(grammar);
        this.parsingTable = new LinkedHashMap<>();
        this.conflictReport = new ArrayList<>();
        this.isLL1 = true;
        buildParsingTable();
    }

    private void buildParsingTable() {
        for (GrammarSymbol A : grammar.getNonTerminals()) {
            parsingTable.put(A, new LinkedHashMap<>());
        }

        for (Production p : grammar.getProductions()) {
            GrammarSymbol A = p.getHead();
            List<GrammarSymbol> alpha = p.getBody();
            Set<GrammarSymbol> firstAlpha = firstFollow.getFirstSequence(alpha);

            for (GrammarSymbol a : firstAlpha) {
                if (!a.isEpsilon()) {
                    addTableEntry(A, a, p);
                }
            }

            if (firstAlpha.contains(GrammarSymbol.epsilon())) {
                Set<GrammarSymbol> followA = firstFollow.getFollow(A);
                for (GrammarSymbol b : followA) {
                    addTableEntry(A, b, p);
                }
            }
        }
    }

    private void addTableEntry(GrammarSymbol A, GrammarSymbol a, Production p) {
        Map<GrammarSymbol, Production> row = parsingTable.get(A);
        if (row.containsKey(a)) {
            Production existing = row.get(a);
            if (!existing.equals(p)) {
                isLL1 = false;
                conflictReport.add("LL(1) CONFLICT at M[" + A.getName() + ", " + a.getName() + "]: Existing: " + existing + " | New: " + p);
            }
        } else {
            row.put(a, p);
        }
    }

    public boolean isLL1() {
        return isLL1;
    }

    public List<String> getConflictReport() {
        return conflictReport;
    }

    public FirstFollow getFirstFollow() {
        return firstFollow;
    }

    public Map<GrammarSymbol, Map<GrammarSymbol, Production>> getParsingTable() {
        return parsingTable;
    }

    public boolean parse(List<Token> tokenList, boolean printTrace) {
        // Map Tokens to Grammar Terminals
        List<GrammarSymbol> inputSymbols = mapTokensToSymbols(tokenList);

        Stack<GrammarSymbol> stack = new Stack<>();
        stack.push(GrammarSymbol.eof());
        stack.push(grammar.getStartSymbol());

        int ip = 0;

        if (printTrace) {
            System.out.println("\n============================================================");
            System.out.println("LL(1) PARSING TRACE");
            System.out.println("============================================================");
            System.out.printf("%-35s %-35s %-30s%n", "STACK", "INPUT", "ACTION");
            System.out.println("----------------------------------------------------------------------------------------------------");
        }

        while (!stack.isEmpty()) {
            GrammarSymbol top = stack.peek();
            GrammarSymbol currentInput = inputSymbols.get(ip);

            String stackStr = formatStack(stack);
            String inputStr = formatInput(inputSymbols, ip);

            if (top.isTerminal() || top.isEpsilon() || top.getName().equals(GrammarSymbol.EOF_NAME)) {
                if (top.getName().equals(currentInput.getName())) {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "Match " + currentInput.getName());
                    }
                    stack.pop();
                    ip++;
                } else if (top.isEpsilon()) {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "Pop ε");
                    }
                    stack.pop();
                } else {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "REJECTED: Mismatch (" + top.getName() + " vs " + currentInput.getName() + ")");
                        System.out.println("----------------------------------------------------------------------------------------------------");
                        System.out.println("LL(1) RESULT: REJECTED");
                    }
                    return false;
                }
            } else if (top.isNonTerminal()) {
                Production prod = parsingTable.get(top).get(currentInput);
                if (prod != null) {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "Apply " + prod);
                    }
                    stack.pop();
                    List<GrammarSymbol> body = prod.getBody();
                    if (!prod.isEpsilonProduction()) {
                        for (int i = body.size() - 1; i >= 0; i--) {
                            stack.push(body.get(i));
                        }
                    }
                } else {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "REJECTED: No table entry M[" + top.getName() + ", " + currentInput.getName() + "]");
                        System.out.println("----------------------------------------------------------------------------------------------------");
                        System.out.println("LL(1) RESULT: REJECTED");
                    }
                    return false;
                }
            }

            if (top.getName().equals(GrammarSymbol.EOF_NAME) && currentInput.getName().equals(GrammarSymbol.EOF_NAME)) {
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", "$", "$", "ACCEPT");
                    System.out.println("----------------------------------------------------------------------------------------------------");
                    System.out.println("LL(1) RESULT: ACCEPTED");
                }
                return true;
            }
        }

        return false;
    }

    public List<GrammarSymbol> mapTokensToSymbols(List<Token> tokens) {
        List<GrammarSymbol> symbols = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            Token t = tokens.get(i);
            if (t.getType() == TokenType.IDENTIFIER) {
                symbols.add(GrammarSymbol.terminal("ID"));
            } else if (t.getType() == TokenType.NUMBER) {
                symbols.add(GrammarSymbol.terminal("NUM"));
            } else if (t.getType() == TokenType.FUNCTION) {
                // FUNC ( ) token sequence mapping
                symbols.add(GrammarSymbol.terminal("FUNC"));
            } else if (t.getType() == TokenType.EOF) {
                symbols.add(GrammarSymbol.eof());
            } else {
                symbols.add(GrammarSymbol.terminal(t.getValue()));
            }
            i++;
        }
        return symbols;
    }

    private String formatStack(Stack<GrammarSymbol> stack) {
        List<GrammarSymbol> list = new ArrayList<>(stack);
        StringBuilder sb = new StringBuilder();
        for (GrammarSymbol s : list) {
            sb.append(s.getName()).append(" ");
        }
        return sb.toString().trim();
    }

    private String formatInput(List<GrammarSymbol> symbols, int ip) {
        StringBuilder sb = new StringBuilder();
        for (int i = ip; i < symbols.size(); i++) {
            sb.append(symbols.get(i).getName()).append(" ");
        }
        return sb.toString().trim();
    }

    public void printFirstFollowSets() {
        System.out.println("\n============================================================");
        System.out.println("FIRST AND FOLLOW SETS");
        System.out.println("============================================================");
        System.out.printf("%-15s %-30s %-30s%n", "NON-TERMINAL", "FIRST", "FOLLOW");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (GrammarSymbol nt : grammar.getNonTerminals()) {
            System.out.printf("%-15s %-30s %-30s%n", nt.getName(), firstFollow.getFirst(nt), firstFollow.getFollow(nt));
        }
    }

    public void printParsingTable() {
        System.out.println("\n============================================================");
        System.out.println("LL(1) PARSING TABLE M[NonTerminal, Terminal]");
        System.out.println("============================================================");
        List<GrammarSymbol> termList = new ArrayList<>(grammar.getTerminals());
        termList.add(GrammarSymbol.eof());

        System.out.printf("%-12s", "NT \\ T");
        for (GrammarSymbol t : termList) {
            System.out.printf("%-20s", t.getName());
        }
        System.out.println();
        System.out.println("-".repeat(12 + termList.size() * 20));

        for (GrammarSymbol nt : grammar.getNonTerminals()) {
            System.out.printf("%-12s", nt.getName());
            for (GrammarSymbol t : termList) {
                Production p = parsingTable.get(nt).get(t);
                String cell = (p != null) ? p.toString() : "-";
                System.out.printf("%-20s", cell);
            }
            System.out.println();
        }
    }
}
