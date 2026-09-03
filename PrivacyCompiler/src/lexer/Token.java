package lexer;

/**
 * Represents a lexical token in the input stream.
 */
public class Token {
    private final TokenType type;
    private final String value;
    private final int line;
    private final int column;

    public Token(TokenType type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }

    public Token(TokenType type, String value) {
        this(type, value, 1, 1);
    }

    public TokenType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        if (type == TokenType.IDENTIFIER) {
            return "ID(" + value + ")";
        } else if (type == TokenType.FUNCTION) {
            return "FUNCTION(" + value + ")";
        } else if (type == TokenType.NUMBER) {
            return "NUM(" + value + ")";
        } else {
            return type.name() + (value != null && !value.isEmpty() && !value.equals(type.name()) ? "(" + value + ")" : "");
        }
    }
}
