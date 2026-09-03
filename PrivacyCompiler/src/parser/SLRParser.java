package parser;

import grammar.*;
import lexer.Token;
import lexer.TokenType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Generic SLR(1) Parser supporting dynamic LR(0) Item Sets, Action/Goto table generation,
 * Shift/Reduce and Reduce/Reduce conflict detection, and tabular execution trace.
 */
public class SLRParser {

    public static class LR0Item {
        private final Production production;
        private final int dotPosition;

        public LR0Item(Production production, int dotPosition) {
            this.production = production;
            this.dotPosition = dotPosition;
        }

        public Production getProduction() {
            return production;
        }

        public int getDotPosition() {
            return dotPosition;
        }

        public boolean isDotAtEnd() {
            return dotPosition >= production.getBody().size() || production.isEpsilonProduction();
        }

        public GrammarSymbol getNextSymbol() {
            if (isDotAtEnd()) return null;
            return production.getBody().get(dotPosition);
        }

        public LR0Item advanceDot() {
            if (isDotAtEnd()) return this;
            return new LR0Item(production, dotPosition + 1);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            LR0Item item = (LR0Item) o;
            return dotPosition == item.dotPosition && Objects.equals(production, item.production);
        }

        @Override
        public int hashCode() {
            return Objects.hash(production, dotPosition);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(production.getHead().getName()).append(" -> ");
            List<GrammarSymbol> body = production.getBody();
            if (production.isEpsilonProduction()) {
                sb.append("·");
            } else {
                for (int i = 0; i < body.size(); i++) {
                    if (i == dotPosition) {
                        sb.append("· ");
                    }
                    sb.append(body.get(i).getName()).append(" ");
                }
                if (dotPosition == body.size()) {
                    sb.append("·");
                }
            }
            return sb.toString().trim();
        }
    }

    public static class ItemSet {
        private final int id;
        private final Set<LR0Item> items;

        public ItemSet(int id, Set<LR0Item> items) {
            this.id = id;
            this.items = items;
        }

        public int getId() {
            return id;
        }

        public Set<LR0Item> getItems() {
            return items;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ItemSet itemSet = (ItemSet) o;
            return Objects.equals(items, itemSet.items);
        }

        @Override
        public int hashCode() {
            return Objects.hash(items);
        }

        @Override
        public String toString() {
            return "I" + id;
        }
    }

    public static class Action {
        public enum ActionType { SHIFT, REDUCE, ACCEPT }

        private final ActionType type;
        private final int stateOrProdId; // State for SHIFT, Production ID for REDUCE
        private final Production reduceProduction;

        public Action(ActionType type, int stateOrProdId, Production reduceProduction) {
            this.type = type;
            this.stateOrProdId = stateOrProdId;
            this.reduceProduction = reduceProduction;
        }

        public static Action shift(int nextState) {
            return new Action(ActionType.SHIFT, nextState, null);
        }

        public static Action reduce(Production p) {
            return new Action(ActionType.REDUCE, p.getId(), p);
        }

        public static Action accept() {
            return new Action(ActionType.ACCEPT, 0, null);
        }

        public ActionType getType() {
            return type;
        }

        public int getStateOrProdId() {
            return stateOrProdId;
        }

        public Production getReduceProduction() {
            return reduceProduction;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Action action = (Action) o;
            return stateOrProdId == action.stateOrProdId && type == action.type && Objects.equals(reduceProduction, action.reduceProduction);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, stateOrProdId, reduceProduction);
        }

        @Override
        public String toString() {
            switch (type) {
                case SHIFT: return "S" + stateOrProdId;
                case REDUCE: return "R" + reduceProduction.getId() + " (" + reduceProduction + ")";
                case ACCEPT: return "acc";
                default: return "";
            }
        }
    }

    private final Grammar grammar;
    private final FirstFollow firstFollow;
    private final List<ItemSet> itemSets;
    private final Map<Integer, Map<GrammarSymbol, Action>> actionTable;
    private final Map<Integer, Map<GrammarSymbol, Integer>> gotoTable;
    private final List<String> conflictReport;

    public SLRParser(Grammar grammar) {
        this.grammar = grammar;
        this.firstFollow = new FirstFollow(grammar);
        this.itemSets = new ArrayList<>();
        this.actionTable = new LinkedHashMap<>();
        this.gotoTable = new LinkedHashMap<>();
        this.conflictReport = new ArrayList<>();

        buildCanonicalCollection();
        buildTables();
    }

    private void buildCanonicalCollection() {
        Production startProd = grammar.getProductions().get(0);
        Set<LR0Item> initItems = new LinkedHashSet<>();
        initItems.add(new LR0Item(startProd, 0));
        Set<LR0Item> startClosure = closure(initItems);

        ItemSet I0 = new ItemSet(0, startClosure);
        itemSets.add(I0);

        boolean addedNewSet = true;
        while (addedNewSet) {
            addedNewSet = false;
            List<ItemSet> currentSets = new ArrayList<>(itemSets);

            for (ItemSet set : currentSets) {
                Set<GrammarSymbol> nextSymbols = getNextSymbols(set);
                for (GrammarSymbol X : nextSymbols) {
                    Set<LR0Item> gotoClosure = gotoSet(set, X);
                    if (!gotoClosure.isEmpty()) {
                        int existingIdx = findExistingSetIndex(gotoClosure);
                        if (existingIdx == -1) {
                            ItemSet newSet = new ItemSet(itemSets.size(), gotoClosure);
                            itemSets.add(newSet);
                            addedNewSet = true;
                        }
                    }
                }
            }
        }
    }

    private Set<LR0Item> closure(Set<LR0Item> items) {
        Set<LR0Item> closureSet = new LinkedHashSet<>(items);
        boolean added = true;

        while (added) {
            added = false;
            Set<LR0Item> temp = new LinkedHashSet<>(closureSet);

            for (LR0Item item : temp) {
                GrammarSymbol B = item.getNextSymbol();
                if (B != null && B.isNonTerminal()) {
                    for (Production p : grammar.getProductionsFor(B)) {
                        LR0Item newItem = new LR0Item(p, 0);
                        if (closureSet.add(newItem)) {
                            added = true;
                        }
                    }
                }
            }
        }
        return closureSet;
    }

    private Set<LR0Item> gotoSet(ItemSet I, GrammarSymbol X) {
        Set<LR0Item> shiftedItems = new LinkedHashSet<>();
        for (LR0Item item : I.getItems()) {
            GrammarSymbol next = item.getNextSymbol();
            if (next != null && next.equals(X)) {
                shiftedItems.add(item.advanceDot());
            }
        }
        return closure(shiftedItems);
    }

    private Set<GrammarSymbol> getNextSymbols(ItemSet set) {
        Set<GrammarSymbol> symbols = new LinkedHashSet<>();
        for (LR0Item item : set.getItems()) {
            GrammarSymbol s = item.getNextSymbol();
            if (s != null) {
                symbols.add(s);
            }
        }
        return symbols;
    }

    private int findExistingSetIndex(Set<LR0Item> items) {
        for (int i = 0; i < itemSets.size(); i++) {
            if (itemSets.get(i).getItems().equals(items)) {
                return i;
            }
        }
        return -1;
    }

    private void buildTables() {
        for (ItemSet set : itemSets) {
            actionTable.put(set.getId(), new LinkedHashMap<>());
            gotoTable.put(set.getId(), new LinkedHashMap<>());
        }

        Production startProd = grammar.getProductions().get(0);

        for (ItemSet set : itemSets) {
            int i = set.getId();

            for (LR0Item item : set.getItems()) {
                if (!item.isDotAtEnd()) {
                    GrammarSymbol a = item.getNextSymbol();
                    Set<LR0Item> gotoClosure = gotoSet(set, a);
                    int j = findExistingSetIndex(gotoClosure);

                    if (j != -1) {
                        if (a.isTerminal()) {
                            addAction(i, a, Action.shift(j));
                        } else if (a.isNonTerminal()) {
                            gotoTable.get(i).put(a, j);
                        }
                    }
                } else {
                    // Dot is at the end
                    Production p = item.getProduction();
                    if (p.getHead().equals(startProd.getHead())) {
                        // S' -> S .
                        addAction(i, GrammarSymbol.eof(), Action.accept());
                    } else {
                        // A -> alpha .
                        Set<GrammarSymbol> followA = firstFollow.getFollow(p.getHead());
                        for (GrammarSymbol a : followA) {
                            addAction(i, a, Action.reduce(p));
                        }
                    }
                }
            }
        }
    }

    private void addAction(int state, GrammarSymbol symbol, Action newAction) {
        Map<GrammarSymbol, Action> row = actionTable.get(state);
        if (row.containsKey(symbol)) {
            Action existing = row.get(symbol);
            if (!existing.equals(newAction)) {
                String conflictType = (existing.getType() == Action.ActionType.SHIFT && newAction.getType() == Action.ActionType.REDUCE)
                        || (existing.getType() == Action.ActionType.REDUCE && newAction.getType() == Action.ActionType.SHIFT)
                        ? "SHIFT/REDUCE CONFLICT" : "REDUCE/REDUCE CONFLICT";

                conflictReport.add(conflictType + " at State I" + state + ", Lookahead '" + symbol.getName() + "': Existing=" + existing + " vs New=" + newAction);
            }
        } else {
            row.put(symbol, newAction);
        }
    }

    public List<String> getConflictReport() {
        return conflictReport;
    }

    public List<ItemSet> getItemSets() {
        return itemSets;
    }

    public void printAugmentedGrammar() {
        System.out.println("\n============================================================");
        System.out.println("AUGMENTED GRAMMAR");
        System.out.println("============================================================");
        for (Production p : grammar.getProductions()) {
            System.out.println("(" + p.getId() + ") " + p);
        }
    }

    public void printItemSets() {
        System.out.println("\n============================================================");
        System.out.println("LR(0) CANONICAL ITEM SETS");
        System.out.println("============================================================");
        for (ItemSet set : itemSets) {
            System.out.println("State I" + set.getId() + ":");
            for (LR0Item item : set.getItems()) {
                System.out.println("   " + item);
            }
            System.out.println();
        }
    }

    public void printActionGotoTables() {
        System.out.println("\n============================================================");
        System.out.println("SLR ACTION AND GOTO TABLES");
        System.out.println("============================================================");

        List<GrammarSymbol> terminals = new ArrayList<>(grammar.getTerminals());
        terminals.add(GrammarSymbol.eof());

        List<GrammarSymbol> nonTerminals = new ArrayList<>(grammar.getNonTerminals());
        nonTerminals.remove(grammar.getStartSymbol()); // remove S'

        System.out.printf("%-8s | ", "STATE");
        for (GrammarSymbol t : terminals) {
            System.out.printf("%-12s", t.getName());
        }
        System.out.print(" | ");
        for (GrammarSymbol nt : nonTerminals) {
            System.out.printf("%-8s", nt.getName());
        }
        System.out.println();
        System.out.println("-".repeat(10 + terminals.size() * 12 + nonTerminals.size() * 8 + 6));

        for (ItemSet set : itemSets) {
            int state = set.getId();
            System.out.printf("I%-7d | ", state);

            for (GrammarSymbol t : terminals) {
                Action act = actionTable.get(state).get(t);
                String actStr = (act != null) ? act.toString() : "-";
                if (actStr.length() > 11) actStr = actStr.substring(0, 11);
                System.out.printf("%-12s", actStr);
            }
            System.out.print(" | ");
            for (GrammarSymbol nt : nonTerminals) {
                Integer gotoState = gotoTable.get(state).get(nt);
                String gotoStr = (gotoState != null) ? String.valueOf(gotoState) : "-";
                System.out.printf("%-8s", gotoStr);
            }
            System.out.println();
        }
    }

    public void printConflictReport() {
        System.out.println("\n============================================================");
        System.out.println("CONFLICT REPORT");
        System.out.println("============================================================");
        if (conflictReport.isEmpty()) {
            System.out.println("No Shift/Reduce or Reduce/Reduce conflicts detected. Grammar is SLR(1)!");
        } else {
            System.out.println("Grammar has " + conflictReport.size() + " conflict(s):");
            for (String conf : conflictReport) {
                System.out.println(" - " + conf);
            }
        }
    }

    public boolean parse(List<Token> tokenList, boolean printTrace) {
        List<GrammarSymbol> inputSymbols = mapTokensToSymbols(tokenList);

        Stack<Integer> stateStack = new Stack<>();
        Stack<GrammarSymbol> symbolStack = new Stack<>();

        stateStack.push(0);
        symbolStack.push(GrammarSymbol.eof());

        int ip = 0;

        if (printTrace) {
            System.out.println("\n============================================================");
            System.out.println("SLR(1) PARSING TRACE");
            System.out.println("============================================================");
            System.out.printf("%-35s %-35s %-30s%n", "STACK", "INPUT", "ACTION");
            System.out.println("----------------------------------------------------------------------------------------------------");
        }

        while (true) {
            int currentState = stateStack.peek();
            GrammarSymbol currentSymbol = inputSymbols.get(ip);

            Action action = actionTable.get(currentState).get(currentSymbol);

            String stackStr = formatStateStack(stateStack);
            String inputStr = formatInput(inputSymbols, ip);

            if (action == null) {
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "REJECTED: Syntax Error at State I" + currentState + ", Symbol " + currentSymbol.getName());
                    System.out.println("----------------------------------------------------------------------------------------------------");
                    System.out.println("SLR(1) RESULT: REJECTED");
                }
                return false;
            }

            if (action.getType() == Action.ActionType.SHIFT) {
                int nextState = action.getStateOrProdId();
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "Shift " + nextState + " (" + currentSymbol.getName() + ")");
                }
                symbolStack.push(currentSymbol);
                stateStack.push(nextState);
                ip++;
            } else if (action.getType() == Action.ActionType.REDUCE) {
                Production p = action.getReduceProduction();
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "Reduce " + p);
                }

                int popCount = p.isEpsilonProduction() ? 0 : p.getBody().size();
                for (int k = 0; k < popCount; k++) {
                    stateStack.pop();
                    symbolStack.pop();
                }

                int topState = stateStack.peek();
                GrammarSymbol head = p.getHead();
                Integer nextState = gotoTable.get(topState).get(head);

                if (nextState == null) {
                    if (printTrace) {
                        System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "REJECTED: GOTO error for state " + topState + " and " + head.getName());
                        System.out.println("SLR(1) RESULT: REJECTED");
                    }
                    return false;
                }

                symbolStack.push(head);
                stateStack.push(nextState);
            } else if (action.getType() == Action.ActionType.ACCEPT) {
                if (printTrace) {
                    System.out.printf("%-35s %-35s %-30s%n", stackStr, inputStr, "ACCEPT");
                    System.out.println("----------------------------------------------------------------------------------------------------");
                    System.out.println("SLR(1) RESULT: ACCEPTED");
                }
                return true;
            }
        }
    }

    private List<GrammarSymbol> mapTokensToSymbols(List<Token> tokens) {
        List<GrammarSymbol> symbols = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            Token t = tokens.get(i);
            if (t.getType() == TokenType.IDENTIFIER) {
                symbols.add(GrammarSymbol.terminal("ID"));
            } else if (t.getType() == TokenType.NUMBER) {
                symbols.add(GrammarSymbol.terminal("NUM"));
            } else if (t.getType() == TokenType.FUNCTION) {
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

    private String formatStateStack(Stack<Integer> stateStack) {
        return stateStack.stream().map(s -> "I" + s).collect(Collectors.joining(" "));
    }

    private String formatInput(List<GrammarSymbol> symbols, int ip) {
        StringBuilder sb = new StringBuilder();
        for (int i = ip; i < symbols.size(); i++) {
            sb.append(symbols.get(i).getName()).append(" ");
        }
        return sb.toString().trim();
    }
}
