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
 * Main Driver executing the complete Privacy Expression Compiler Pipeline:
 * Lexer -> Recursive Descent -> LL(1) -> Operator Precedence -> SLR(1).
 * Also supports launching the Swing GUI visualizer with '--gui' flag.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && ("--gui".equalsIgnoreCase(args[0]) || "gui".equalsIgnoreCase(args[0]))) {
            VisualizerMain.main(args);
            return;
        }

        String expression = "PrivacyScore = (privacyBudget() * dataProtectionLevel()) + (noiseStrength() * clientTrust()) - exposureRisk() / communicationFrequency() + securityBonus()";

        if (args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            expression = args[0];
        }

        System.out.println("============================================================");
        System.out.println("PRIVACY EXPRESSION COMPILER");
        System.out.println("Lexical Analysis, LL(1), Operator-Precedence, and SLR(1)");
        System.out.println("============================================================");
        System.out.println("1. PRIMARY DEMONSTRATION EXPRESSION:");
        System.out.println("   " + expression);

        // Stage 1: Lexical Analysis
        System.out.println("\n2. LEXICAL ANALYSIS & TOKEN STREAM:");
        Lexer lexer = new Lexer(expression);
        List<Token> tokens = lexer.tokenize();

        System.out.println("------------------------------------------------------------");
        for (int i = 0; i < tokens.size(); i++) {
            System.out.printf("Token [%2d]: %s%n", i, tokens.get(i));
        }

        // Stage 2: Recursive Descent Parser & Parse Tree
        System.out.println("\n3. RECURSIVE DESCENT PARSING:");
        RecursiveDescentParser rdParser = new RecursiveDescentParser(tokens);
        ParseTreeNode parseTree = rdParser.parse();

        if (parseTree != null) {
            System.out.println("   RECURSIVE DESCENT RESULT: ACCEPTED");
            System.out.println("\n4. PARSE TREE GENERATION:");
            System.out.print(parseTree.toTreeString());
        } else {
            System.out.println("   RECURSIVE DESCENT RESULT: REJECTED (" + rdParser.getErrorMessage() + ")");
        }

        // Stage 3: LL(1) Table-Driven Parsing
        System.out.println("\n5. LL(1) PREDICTIVE PARSER:");
        Grammar ll1Grammar = Grammar.createLL1Grammar();
        LL1Parser ll1Parser = new LL1Parser(ll1Grammar);
        ll1Parser.printFirstFollowSets();
        ll1Parser.printParsingTable();

        if (!ll1Parser.getConflictReport().isEmpty()) {
            System.out.println("\nLL(1) CONFLICT REPORT:");
            for (String c : ll1Parser.getConflictReport()) System.out.println(" - " + c);
        } else {
            System.out.println("\nGrammar is LL(1): YES");
        }

        ll1Parser.parse(tokens, true);

        // Stage 4: Operator-Precedence Parsing
        System.out.println("\n6. OPERATOR-PRECEDENCE PARSER:");
        OperatorPrecedenceParser opParser = new OperatorPrecedenceParser();
        opParser.printPrecedenceTable();
        opParser.parse(tokens, true);

        // Stage 5: Generic SLR(1) Parsing
        System.out.println("\n7. GENERIC SLR(1) PARSER:");
        Grammar slrGrammar = Grammar.createSLRGrammar();
        SLRParser slrParser = new SLRParser(slrGrammar);

        slrParser.printAugmentedGrammar();
        slrParser.printItemSets();
        slrParser.printActionGotoTables();
        slrParser.printConflictReport();
        slrParser.parse(tokens, true);

        // Stage 6: Final Comparison Table
        printParserComparisonTable();

        // Stage 7: Time & Space Complexity Summary
        printComplexitySummary();
    }

    private static void printParserComparisonTable() {
        System.out.println("\n====================================================================================================");
        System.out.println("PARSER COMPARISON MATRIX");
        System.out.println("====================================================================================================");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Feature", "Recursive Descent", "LL(1)", "Operator Precedence", "SLR(1)");
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Top-down / Bottom-up", "Top-Down", "Top-Down", "Bottom-Up", "Bottom-Up");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Function calls", "Supported", "Supported", "Supported (atomic)", "Supported");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Arithmetic expressions", "Supported", "Supported", "Supported", "Supported");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Parentheses", "Supported", "Supported", "Supported", "Supported");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "FIRST / FOLLOW", "Implicit", "Explicit", "Not Required", "Explicit");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Explicit stack", "Call Stack", "Stack<Symbol>", "List/Stack<Symbol>", "Stack<State,Symbol>");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Parse tree", "Explicit Tree", "Derivation Tree", "Reduction History", "Syntax Tree");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Grammar restrictions", "No Left Recursion", "LL(1) (No LR/Amb)", "Operator Grammar", "SLR(1) (No S/R, R/R)");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Error handling", "Method exceptions", "Table gaps", "Relation gaps", "Error entries");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Extensibility", "High (Add method)", "High (Regenerate)", "Medium (Add rels)", "High (Regenerate)");
        System.out.printf("%-24s %-18s %-18s %-20s %-18s%n", "Implementation effort", "Low", "Medium", "Medium", "High");
        System.out.println("====================================================================================================");
    }

    private static void printComplexitySummary() {
        System.out.println("\n============================================================");
        System.out.println("TIME & SPACE COMPLEXITY ANALYSIS");
        System.out.println("============================================================");
        System.out.println("1. Lexical Analysis:         Time: O(N), Space: O(N) tokens");
        System.out.println("2. Recursive Descent:        Time: O(N), Space: O(D) recursion depth");
        System.out.println("3. LL(1) Table Construction: Time: O(|V| + |P|), Space: O(|V| * |T|)");
        System.out.println("   LL(1) Parsing:            Time: O(N), Space: O(N) stack size");
        System.out.println("4. Operator Precedence:      Time: O(N), Space: O(N) stack size");
        System.out.println("5. SLR(1) Item Set / Tables: Time: O(2^|P|), Space: O(States * (|T| + |V|))");
        System.out.println("   SLR(1) Parsing:           Time: O(N), Space: O(N) stack size");
        System.out.println("============================================================");
    }
}
