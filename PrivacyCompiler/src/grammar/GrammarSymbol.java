package grammar;

import java.util.Objects;

/**
 * Represents a symbol (Terminal, Non-Terminal, Epsilon) in formal grammar.
 */
public class GrammarSymbol {
    public static final String EPSILON_NAME = "ε";
    public static final String EOF_NAME = "$";

    private final String name;
    private final SymbolType type;

    public GrammarSymbol(String name, SymbolType type) {
        this.name = name;
        this.type = type;
    }

    public static GrammarSymbol terminal(String name) {
        return new GrammarSymbol(name, SymbolType.TERMINAL);
    }

    public static GrammarSymbol nonTerminal(String name) {
        return new GrammarSymbol(name, SymbolType.NON_TERMINAL);
    }

    public static GrammarSymbol epsilon() {
        return new GrammarSymbol(EPSILON_NAME, SymbolType.EPSILON);
    }

    public static GrammarSymbol eof() {
        return new GrammarSymbol(EOF_NAME, SymbolType.TERMINAL);
    }

    public String getName() {
        return name;
    }

    public SymbolType getType() {
        return type;
    }

    public boolean isTerminal() {
        return type == SymbolType.TERMINAL;
    }

    public boolean isNonTerminal() {
        return type == SymbolType.NON_TERMINAL;
    }

    public boolean isEpsilon() {
        return type == SymbolType.EPSILON || EPSILON_NAME.equals(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GrammarSymbol that = (GrammarSymbol) o;
        return Objects.equals(name, that.name) && type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type);
    }

    @Override
    public String toString() {
        return name;
    }
}
