package grammar;

import java.util.*;

/**
 * Formal Grammar representation holding non-terminals, terminals, start symbol, and production rules.
 */
public class Grammar {
    private final Set<GrammarSymbol> nonTerminals;
    private final Set<GrammarSymbol> terminals;
    private final GrammarSymbol startSymbol;
    private final List<Production> productions;

    public Grammar(GrammarSymbol startSymbol) {
        this.startSymbol = startSymbol;
        this.nonTerminals = new LinkedHashSet<>();
        this.terminals = new LinkedHashSet<>();
        this.productions = new ArrayList<>();
        this.nonTerminals.add(startSymbol);
    }

    public void addProduction(Production production) {
        productions.add(production);
        nonTerminals.add(production.getHead());
        for (GrammarSymbol s : production.getBody()) {
            if (s.isNonTerminal()) {
                nonTerminals.add(s);
            } else if (s.isTerminal()) {
                terminals.add(s);
            }
        }
    }

    public Set<GrammarSymbol> getNonTerminals() {
        return Collections.unmodifiableSet(nonTerminals);
    }

    public Set<GrammarSymbol> getTerminals() {
        return Collections.unmodifiableSet(terminals);
    }

    public GrammarSymbol getStartSymbol() {
        return startSymbol;
    }

    public List<Production> getProductions() {
        return Collections.unmodifiableList(productions);
    }

    public List<Production> getProductionsFor(GrammarSymbol nonTerminal) {
        List<Production> result = new ArrayList<>();
        for (Production p : productions) {
            if (p.getHead().equals(nonTerminal)) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * Creates LL(1) non-left-recursive grammar for Privacy Expressions.
     */
    public static Grammar createLL1Grammar() {
        GrammarSymbol S = GrammarSymbol.nonTerminal("S");
        GrammarSymbol E = GrammarSymbol.nonTerminal("E");
        GrammarSymbol EPrime = GrammarSymbol.nonTerminal("E'");
        GrammarSymbol T = GrammarSymbol.nonTerminal("T");
        GrammarSymbol TPrime = GrammarSymbol.nonTerminal("T'");
        GrammarSymbol F = GrammarSymbol.nonTerminal("F");

        GrammarSymbol id = GrammarSymbol.terminal("ID");
        GrammarSymbol num = GrammarSymbol.terminal("NUM");
        GrammarSymbol func = GrammarSymbol.terminal("FUNC");
        GrammarSymbol assign = GrammarSymbol.terminal("=");
        GrammarSymbol plus = GrammarSymbol.terminal("+");
        GrammarSymbol minus = GrammarSymbol.terminal("-");
        GrammarSymbol mult = GrammarSymbol.terminal("*");
        GrammarSymbol div = GrammarSymbol.terminal("/");
        GrammarSymbol lparen = GrammarSymbol.terminal("(");
        GrammarSymbol rparen = GrammarSymbol.terminal(")");
        GrammarSymbol eps = GrammarSymbol.epsilon();

        Grammar g = new Grammar(S);
        int pid = 1;

        // S -> ID = E
        g.addProduction(new Production(pid++, S, id, assign, E));

        // E -> T E'
        g.addProduction(new Production(pid++, E, T, EPrime));

        // E' -> + T E' | - T E' | ε
        g.addProduction(new Production(pid++, EPrime, plus, T, EPrime));
        g.addProduction(new Production(pid++, EPrime, minus, T, EPrime));
        g.addProduction(new Production(pid++, EPrime, eps));

        // T -> F T'
        g.addProduction(new Production(pid++, T, F, TPrime));

        // T' -> * F T' | / F T' | ε
        g.addProduction(new Production(pid++, TPrime, mult, F, TPrime));
        g.addProduction(new Production(pid++, TPrime, div, F, TPrime));
        g.addProduction(new Production(pid++, TPrime, eps));

        // F -> ( E ) | ID | NUM | FUNC ( )
        g.addProduction(new Production(pid++, F, lparen, E, rparen));
        g.addProduction(new Production(pid++, F, id));
        g.addProduction(new Production(pid++, F, num));
        g.addProduction(new Production(pid++, F, func, lparen, rparen));

        return g;
    }

    /**
     * Creates SLR(1) Grammar for Privacy Expressions (Augmented).
     */
    public static Grammar createSLRGrammar() {
        GrammarSymbol SPrime = GrammarSymbol.nonTerminal("S'");
        GrammarSymbol S = GrammarSymbol.nonTerminal("S");
        GrammarSymbol E = GrammarSymbol.nonTerminal("E");
        GrammarSymbol T = GrammarSymbol.nonTerminal("T");
        GrammarSymbol F = GrammarSymbol.nonTerminal("F");

        GrammarSymbol id = GrammarSymbol.terminal("ID");
        GrammarSymbol num = GrammarSymbol.terminal("NUM");
        GrammarSymbol func = GrammarSymbol.terminal("FUNC");
        GrammarSymbol assign = GrammarSymbol.terminal("=");
        GrammarSymbol plus = GrammarSymbol.terminal("+");
        GrammarSymbol minus = GrammarSymbol.terminal("-");
        GrammarSymbol mult = GrammarSymbol.terminal("*");
        GrammarSymbol div = GrammarSymbol.terminal("/");
        GrammarSymbol lparen = GrammarSymbol.terminal("(");
        GrammarSymbol rparen = GrammarSymbol.terminal(")");

        Grammar g = new Grammar(SPrime);
        int pid = 0;

        // 0: S' -> S
        g.addProduction(new Production(pid++, SPrime, S));

        // 1: S -> ID = E
        g.addProduction(new Production(pid++, S, id, assign, E));

        // 2: E -> E + T
        // 3: E -> E - T
        // 4: E -> T
        g.addProduction(new Production(pid++, E, E, plus, T));
        g.addProduction(new Production(pid++, E, E, minus, T));
        g.addProduction(new Production(pid++, E, T));

        // 5: T -> T * F
        // 6: T -> T / F
        // 7: T -> F
        g.addProduction(new Production(pid++, T, T, mult, F));
        g.addProduction(new Production(pid++, T, T, div, F));
        g.addProduction(new Production(pid++, T, F));

        // 8: F -> ( E )
        // 9: F -> ID
        // 10: F -> NUM
        // 11: F -> FUNC ( )
        g.addProduction(new Production(pid++, F, lparen, E, rparen));
        g.addProduction(new Production(pid++, F, id));
        g.addProduction(new Production(pid++, F, num));
        g.addProduction(new Production(pid++, F, func, lparen, rparen));

        return g;
    }
}
