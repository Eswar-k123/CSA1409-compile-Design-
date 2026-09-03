package lexer;

import java.util.ArrayList;
import java.util.List;

/**
 * Handwritten Lexical Analyzer for Privacy Expressions.
 */
public class Lexer {
    private final String input;
    private int position;
    private int line;
    private int column;

    public Lexer(String input) {
        this.input = input != null ? input : "";
        this.position = 0;
        this.line = 1;
        this.column = 1;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (position < input.length()) {
            char current = input.charAt(position);

            // Skip whitespace
            if (Character.isWhitespace(current)) {
                if (current == '\n') {
                    line++;
                    column = 1;
                } else {
                    column++;
                }
                position++;
                continue;
            }

            int startCol = column;

            // Identifiers / Functions
            if (Character.isLetter(current) || current == '_') {
                StringBuilder sb = new StringBuilder();
                while (position < input.length() && 
                      (Character.isLetterOrDigit(input.charAt(position)) || input.charAt(position) == '_')) {
                    sb.append(input.charAt(position));
                    position++;
                    column++;
                }
                String name = sb.toString();

                // Look ahead to see if followed by '('
                boolean followedByLParen = isNextCharLParen();

                if (PrivacyFunctionRegistry.isPrivacyFunction(name) && followedByLParen) {
                    tokens.add(new Token(TokenType.FUNCTION, name, line, startCol));
                } else {
                    tokens.add(new Token(TokenType.IDENTIFIER, name, line, startCol));
                }
                continue;
            }

            // Numbers
            if (Character.isDigit(current)) {
                StringBuilder sb = new StringBuilder();
                boolean hasDot = false;
                while (position < input.length() && 
                      (Character.isDigit(input.charAt(position)) || input.charAt(position) == '.')) {
                    char c = input.charAt(position);
                    if (c == '.') {
                        if (hasDot) break; // second dot
                        hasDot = true;
                    }
                    sb.append(c);
                    position++;
                    column++;
                }
                tokens.add(new Token(TokenType.NUMBER, sb.toString(), line, startCol));
                continue;
            }

            // Operators and Punctuation
            switch (current) {
                case '+':
                    tokens.add(new Token(TokenType.PLUS, "+", line, startCol));
                    break;
                case '-':
                    tokens.add(new Token(TokenType.MINUS, "-", line, startCol));
                    break;
                case '*':
                    tokens.add(new Token(TokenType.MULTIPLY, "*", line, startCol));
                    break;
                case '/':
                    tokens.add(new Token(TokenType.DIVIDE, "/", line, startCol));
                    break;
                case '=':
                    tokens.add(new Token(TokenType.ASSIGN, "=", line, startCol));
                    break;
                case '(':
                    tokens.add(new Token(TokenType.LPAREN, "(", line, startCol));
                    break;
                case ')':
                    tokens.add(new Token(TokenType.RPAREN, ")", line, startCol));
                    break;
                default:
                    tokens.add(new Token(TokenType.UNKNOWN, String.valueOf(current), line, startCol));
                    break;
            }

            position++;
            column++;
        }

        tokens.add(new Token(TokenType.EOF, "$", line, column));
        return tokens;
    }

    private boolean isNextCharLParen() {
        int tempPos = position;
        while (tempPos < input.length() && Character.isWhitespace(input.charAt(tempPos))) {
            tempPos++;
        }
        return tempPos < input.length() && input.charAt(tempPos) == '(';
    }
}
