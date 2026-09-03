package tests;

import grammar.Grammar;
import lexer.Lexer;
import lexer.Token;
import parser.LL1Parser;
import parser.OperatorPrecedenceParser;
import parser.RecursiveDescentParser;
import parser.SLRParser;
import tree.ParseTreeNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Test Suite validating all 11 privacy functions, expression combinations,
 * legacy identifier syntax, and error recovery/rejection of invalid expressions.
 */
public class ParserTest {
    private static int totalTests = 0;
    private static int passedTests = 0;

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("PRIVACY EXPRESSION COMPILER - AUTOMATED TEST SUITE");
        System.out.println("============================================================");

        Grammar ll1Grammar = Grammar.createLL1Grammar();
        Grammar slrGrammar = Grammar.createSLRGrammar();

        LL1Parser ll1Parser = new LL1Parser(ll1Grammar);
        OperatorPrecedenceParser opParser = new OperatorPrecedenceParser();
        SLRParser slrParser = new SLRParser(slrGrammar);

        // 1. Test All 11 Individual Privacy Functions
        String[] singleFuncs = {
            "privacyBudget", "addNoise", "secureAggregate", "dataProtectionLevel",
            "noiseStrength", "clientTrust", "exposureRisk", "communicationFrequency",
            "securityBonus", "privacyRisk", "anonymizeData"
        };

        System.out.println("\n--- Category 1: Individual Privacy Function Calls ---");
        for (String func : singleFuncs) {
            String expr = "PrivacyScore = " + func + "()";
            testValidExpression(expr, ll1Parser, opParser, slrParser);
        }

        // 2. Combination Expressions
        System.out.println("\n--- Category 2: Combined Privacy Expressions ---");
        String[] combinedExprs = {
            "PrivacyScore = privacyBudget() + addNoise()",
            "PrivacyScore = addNoise() * secureAggregate()",
            "PrivacyScore = (privacyBudget() + addNoise()) * secureAggregate()",
            "PrivacyScore = privacyRisk() - exposureRisk() / communicationFrequency()",
            "PrivacyScore = privacyBudget() + addNoise() * secureAggregate() - privacyRisk()",
            "PrivacyScore = (privacyBudget() * dataProtectionLevel()) + (noiseStrength() * clientTrust()) - exposureRisk() / communicationFrequency() + securityBonus()"
        };
        for (String expr : combinedExprs) {
            testValidExpression(expr, ll1Parser, opParser, slrParser);
        }

        // 3. Legacy Identifier Syntax (without ())
        System.out.println("\n--- Category 3: Legacy Identifier Syntax ---");
        String[] legacyExprs = {
            "PrivacyScore = privacyBudget",
            "PrivacyScore = (privacyBudget * dataProtectionLevel) + (noiseStrength * clientTrust) - exposureRisk / communicationFrequency + securityBonus",
            "PrivacyScore = privacyBudget + 10 * 3.14"
        };
        for (String expr : legacyExprs) {
            testValidExpression(expr, ll1Parser, opParser, slrParser);
        }

        // 4. Invalid Input Rejection Tests
        System.out.println("\n--- Category 4: Invalid Expression Rejection Tests ---");
        String[] invalidExprs = {
            "PrivacyScore = privacyBudget(",
            "PrivacyScore = privacyBudget())",
            "PrivacyScore = privacyBudget(123)",
            "PrivacyScore = unknownFunction()",
            "PrivacyScore = + addNoise()",
            "PrivacyScore = addNoise() *",
            "PrivacyScore = (privacyBudget() + addNoise()",
            "PrivacyScore = * privacyBudget()"
        };
        for (String expr : invalidExprs) {
            testInvalidExpression(expr, ll1Parser, opParser, slrParser);
        }

        System.out.println("\n============================================================");
        System.out.printf("TEST SUMMARY: %d / %d TESTS PASSED (%.1f%% success rate)%n",
                passedTests, totalTests, (passedTests * 100.0 / totalTests));
        System.out.println("============================================================");

        if (passedTests < totalTests) {
            System.exit(1);
        }
    }

    private static void testValidExpression(String expr, LL1Parser ll1, OperatorPrecedenceParser op, SLRParser slr) {
        totalTests++;
        System.out.printf("Test %2d: VALID -> %s%n", totalTests, expr);

        Lexer lexer = new Lexer(expr);
        List<Token> tokens = lexer.tokenize();

        RecursiveDescentParser rd = new RecursiveDescentParser(tokens);
        ParseTreeNode tree = rd.parse();
        boolean rdSuccess = (tree != null);

        boolean ll1Success = ll1.parse(tokens, false);
        boolean opSuccess = op.parse(tokens, false);
        boolean slrSuccess = slr.parse(tokens, false);

        boolean allPassed = rdSuccess && ll1Success && opSuccess && slrSuccess;

        if (allPassed) {
            passedTests++;
            System.out.println("        [PASS] (RD: OK, LL1: OK, OpPrec: OK, SLR: OK)");
        } else {
            System.out.printf("        [FAIL] (RD: %s, LL1: %s, OpPrec: %s, SLR: %s)%n",
                    rdSuccess ? "OK" : "FAIL (" + rd.getErrorMessage() + ")",
                    ll1Success ? "OK" : "FAIL",
                    opSuccess ? "OK" : "FAIL",
                    slrSuccess ? "OK" : "FAIL");
        }
    }

    private static void testInvalidExpression(String expr, LL1Parser ll1, OperatorPrecedenceParser op, SLRParser slr) {
        totalTests++;
        System.out.printf("Test %2d: INVALID -> %s%n", totalTests, expr);

        Lexer lexer = new Lexer(expr);
        List<Token> tokens = lexer.tokenize();

        RecursiveDescentParser rd = new RecursiveDescentParser(tokens);
        ParseTreeNode tree = rd.parse();
        boolean rdRejected = (tree == null);

        boolean ll1Rejected = !ll1.parse(tokens, false);
        boolean opRejected = !op.parse(tokens, false);
        boolean slrRejected = !slr.parse(tokens, false);

        boolean allRejected = rdRejected && ll1Rejected && opRejected && slrRejected;

        if (allRejected) {
            passedTests++;
            System.out.println("        [PASS] Rejection verified across all parsers.");
        } else {
            System.out.printf("        [FAIL] (RD: %s, LL1: %s, OpPrec: %s, SLR: %s)%n",
                    rdRejected ? "REJECTED" : "ACCEPTED (Should fail!)",
                    ll1Rejected ? "REJECTED" : "ACCEPTED (Should fail!)",
                    opRejected ? "REJECTED" : "ACCEPTED (Should fail!)",
                    slrRejected ? "REJECTED" : "ACCEPTED (Should fail!)");
        }
    }
}
