%{
/*
 * Privacy Functions Lexical Specification (FLEX / LEX)
 * Compiler Design Laboratory Reference Specification
 */
#include <stdio.h>
#include <stdlib.h>

enum TokenType {
    TOK_ID = 258,
    TOK_NUM,
    TOK_FUNC,
    TOK_PLUS,
    TOK_MINUS,
    TOK_MULT,
    TOK_DIV,
    TOK_ASSIGN,
    TOK_LPAREN,
    TOK_RPAREN,
    TOK_ERROR
};
%}

%option noyywrap

DIGIT       [0-9]
LETTER      [a-zA-Z_]
ID          {LETTER}({LETTER}|{DIGIT})*
NUMBER      {DIGIT}+(\.{DIGIT}+)?
WS          [ \t\r\n]+

/* 11 Privacy Functions */
PRIVACY_FUNC ("privacyBudget"|"addNoise"|"secureAggregate"|"dataProtectionLevel"|"noiseStrength"|"clientTrust"|"exposureRisk"|"communicationFrequency"|"securityBonus"|"privacyRisk"|"anonymizeData")

%%

{WS}            { /* Ignore whitespace */ }

{PRIVACY_FUNC}  { printf("TOKEN: FUNCTION(%s)\n", yytext); return TOK_FUNC; }
{NUMBER}        { printf("TOKEN: NUM(%s)\n", yytext); return TOK_NUM; }
{ID}            { printf("TOKEN: ID(%s)\n", yytext); return TOK_ID; }

"+"             { printf("TOKEN: PLUS\n"); return TOK_PLUS; }
"-"             { printf("TOKEN: MINUS\n"); return TOK_MINUS; }
"*"             { printf("TOKEN: MULTIPLY\n"); return TOK_MULT; }
"/"             { printf("TOKEN: DIVIDE\n"); return TOK_DIV; }
"="             { printf("TOKEN: ASSIGN\n"); return TOK_ASSIGN; }
"("             { printf("TOKEN: LPAREN\n"); return TOK_LPAREN; }
")"             { printf("TOKEN: RPAREN\n"); return TOK_RPAREN; }

.               { printf("TOKEN: UNKNOWN(%s)\n", yytext); return TOK_ERROR; }

%%

int main(int argc, char **argv) {
    printf("--- FLEX Lexical Analyzer Execution ---\n");
    yylex();
    return 0;
}
