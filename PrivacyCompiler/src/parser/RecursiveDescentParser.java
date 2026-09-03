package parser;

import lexer.Token;
import lexer.TokenType;
import lexer.PrivacyFunctionRegistry;
import tree.ParseTreeNode;

import java.util.List;

/**
 * Top-Down Recursive Descent Parser for Privacy Expressions.
 */
public class RecursiveDescentParser {
    private final List<Token> tokens;
    private int current;
    private String errorMessage;

    public RecursiveDescentParser(List<Token> tokens) {
        this.tokens = tokens;
        this.current = 0;
        this.errorMessage = null;
    }

    private Token peek() {
        if (current < tokens.size()) {
            return tokens.get(current);
        }
        return tokens.get(tokens.size() - 1);
    }

    private Token advance() {
        Token token = peek();
        if (current < tokens.size()) {
            current++;
        }
        return token;
    }

    private boolean match(TokenType type) {
        if (peek().getType() == type) {
            advance();
            return true;
        }
        return false;
    }

    private Token expect(TokenType type, String errorMessage) throws Exception {
        if (peek().getType() == type) {
            return advance();
        }
        throw new Exception(errorMessage + " Found: " + peek());
    }

    public ParseTreeNode parse() {
        try {
            this.current = 0;
            this.errorMessage = null;
            ParseTreeNode root = parseS();
            if (peek().getType() != TokenType.EOF) {
                throw new Exception("Unexpected tokens remaining after end of expression: " + peek());
            }
            return root;
        } catch (Exception e) {
            this.errorMessage = e.getMessage();
            return null;
        }
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    // S -> ID = E
    private ParseTreeNode parseS() throws Exception {
        ParseTreeNode node = new ParseTreeNode("S");
        Token idTok = expect(TokenType.IDENTIFIER, "Expected identifier on left-hand side of assignment.");
        node.addChild(new ParseTreeNode("ID", idTok.getValue()));

        Token assignTok = expect(TokenType.ASSIGN, "Expected '=' operator in assignment.");
        node.addChild(new ParseTreeNode("ASSIGN", assignTok.getValue()));

        node.addChild(parseE());
        return node;
    }

    // E -> T E'
    private ParseTreeNode parseE() throws Exception {
        ParseTreeNode node = new ParseTreeNode("E");
        node.addChild(parseT());
        node.addChild(parseEPrime());
        return node;
    }

    // E' -> + T E' | - T E' | ε
    private ParseTreeNode parseEPrime() throws Exception {
        ParseTreeNode node = new ParseTreeNode("E'");
        if (peek().getType() == TokenType.PLUS) {
            Token tok = advance();
            node.addChild(new ParseTreeNode("PLUS", tok.getValue()));
            node.addChild(parseT());
            node.addChild(parseEPrime());
        } else if (peek().getType() == TokenType.MINUS) {
            Token tok = advance();
            node.addChild(new ParseTreeNode("MINUS", tok.getValue()));
            node.addChild(parseT());
            node.addChild(parseEPrime());
        } else {
            node.addChild(new ParseTreeNode("ε"));
        }
        return node;
    }

    // T -> F T'
    private ParseTreeNode parseT() throws Exception {
        ParseTreeNode node = new ParseTreeNode("T");
        node.addChild(parseF());
        node.addChild(parseTPrime());
        return node;
    }

    // T' -> * F T' | / F T' | ε
    private ParseTreeNode parseTPrime() throws Exception {
        ParseTreeNode node = new ParseTreeNode("T'");
        if (peek().getType() == TokenType.MULTIPLY) {
            Token tok = advance();
            node.addChild(new ParseTreeNode("MULT", tok.getValue()));
            node.addChild(parseF());
            node.addChild(parseTPrime());
        } else if (peek().getType() == TokenType.DIVIDE) {
            Token tok = advance();
            node.addChild(new ParseTreeNode("DIV", tok.getValue()));
            node.addChild(parseF());
            node.addChild(parseTPrime());
        } else {
            node.addChild(new ParseTreeNode("ε"));
        }
        return node;
    }

    // F -> ( E ) | ID | NUM | FUNC ( )
    private ParseTreeNode parseF() throws Exception {
        ParseTreeNode node = new ParseTreeNode("F");
        Token token = peek();

        if (token.getType() == TokenType.LPAREN) {
            advance();
            node.addChild(new ParseTreeNode("LPAREN", "("));
            node.addChild(parseE());
            expect(TokenType.RPAREN, "Expected closing ')' after expression.");
            node.addChild(new ParseTreeNode("RPAREN", ")"));
        } else if (token.getType() == TokenType.FUNCTION) {
            node.addChild(parseFunc());
        } else if (token.getType() == TokenType.IDENTIFIER) {
            // Check if identifier is followed by '(' but was unrecognized
            Token idTok = advance();
            if (peek().getType() == TokenType.LPAREN) {
                if (!PrivacyFunctionRegistry.isPrivacyFunction(idTok.getValue())) {
                    throw new Exception("Unknown privacy function call: '" + idTok.getValue() + "()'.");
                }
            }
            node.addChild(new ParseTreeNode("ID", idTok.getValue()));
        } else if (token.getType() == TokenType.NUMBER) {
            Token numTok = advance();
            node.addChild(new ParseTreeNode("NUM", numTok.getValue()));
        } else {
            throw new Exception("Expected factor (number, identifier, function call, or parenthesis), found: " + token);
        }
        return node;
    }

    // FUNC ( )
    private ParseTreeNode parseFunc() throws Exception {
        ParseTreeNode node = new ParseTreeNode("FUNC");
        Token funcTok = expect(TokenType.FUNCTION, "Expected privacy function name.");
        node.addChild(new ParseTreeNode("FUNC_NAME", funcTok.getValue()));

        expect(TokenType.LPAREN, "Expected '(' after function name " + funcTok.getValue());
        node.addChild(new ParseTreeNode("LPAREN", "("));

        expect(TokenType.RPAREN, "Expected ')' after '(' in function call " + funcTok.getValue() + "()");
        node.addChild(new ParseTreeNode("RPAREN", ")"));

        return node;
    }
}
