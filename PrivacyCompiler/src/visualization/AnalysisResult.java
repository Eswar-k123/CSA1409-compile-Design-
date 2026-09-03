package visualization;

import grammar.Grammar;
import lexer.Lexer;
import lexer.Token;
import parser.LL1Parser;
import parser.OperatorPrecedenceParser;
import parser.RecursiveDescentParser;
import parser.SLRParser;
import tree.ParseTreeNode;

import java.util.List;

/**
 * Encapsulates the results of running all compiler stages on an input expression.
 */
public class AnalysisResult {
    private final String expression;
    private final List<Token> tokens;
    private final ParseTreeNode parseTree;
    private final String rdError;
    private final boolean rdSuccess;

    private final Grammar ll1Grammar;
    private final LL1Parser ll1Parser;
    private final boolean ll1Success;

    private final OperatorPrecedenceParser opParser;
    private final boolean opSuccess;

    private final Grammar slrGrammar;
    private final SLRParser slrParser;
    private final boolean slrSuccess;

    public AnalysisResult(String expression) {
        this.expression = expression;

        // 1. Lexer
        Lexer lexer = new Lexer(expression);
        this.tokens = lexer.tokenize();

        // 2. Recursive Descent
        RecursiveDescentParser rd = new RecursiveDescentParser(this.tokens);
        this.parseTree = rd.parse();
        this.rdError = rd.getErrorMessage();
        this.rdSuccess = (this.parseTree != null);

        // 3. LL(1)
        this.ll1Grammar = Grammar.createLL1Grammar();
        this.ll1Parser = new LL1Parser(this.ll1Grammar);
        this.ll1Success = this.ll1Parser.parse(this.tokens, false);

        // 4. Operator Precedence
        this.opParser = new OperatorPrecedenceParser();
        this.opSuccess = this.opParser.parse(this.tokens, false);

        // 5. Generic SLR(1)
        this.slrGrammar = Grammar.createSLRGrammar();
        this.slrParser = new SLRParser(this.slrGrammar);
        this.slrSuccess = this.slrParser.parse(this.tokens, false);
    }

    public String getExpression() {
        return expression;
    }

    public List<Token> getTokens() {
        return tokens;
    }

    public ParseTreeNode getParseTree() {
        return parseTree;
    }

    public String getRdError() {
        return rdError;
    }

    public boolean isRdSuccess() {
        return rdSuccess;
    }

    public Grammar getLl1Grammar() {
        return ll1Grammar;
    }

    public LL1Parser getLl1Parser() {
        return ll1Parser;
    }

    public boolean isLl1Success() {
        return ll1Success;
    }

    public OperatorPrecedenceParser getOpParser() {
        return opParser;
    }

    public boolean isOpSuccess() {
        return opSuccess;
    }

    public Grammar getSlrGrammar() {
        return slrGrammar;
    }

    public SLRParser getSlrParser() {
        return slrParser;
    }

    public boolean isSlrSuccess() {
        return slrSuccess;
    }

    public boolean isOverallSuccess() {
        return rdSuccess && ll1Success && opSuccess && slrSuccess;
    }
}
