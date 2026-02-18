/* Scanner.flex - JFlex Lexical Specification
   CS4031 Compiler Construction - Assignment 01 Part 2

   Token Types: KEYWORD, IDENTIFIER, INTEGER, FLOAT, STRING, BOOLEAN, COMMENT, ERROR
*/

package jflexScanner;

import java.io.*;
import java.util.*;

%%

%class      Yylex
%public
%unicode
%line
%column
%type       Token

%{
    private int totalTokens     = 0;
    private int commentsRemoved = 0;
    private final Map<TokenType, Integer> tokenCounts = new EnumMap<>(TokenType.class);
    private final SymbolTable  symbolTable  = new SymbolTable();
    private final ErrorHandler errorHandler = new ErrorHandler();

    private Token token(TokenType type, String lexeme) {
        int ln  = yyline + 1;
        int col = yycolumn + 1;
        Token t = new Token(type, lexeme, ln, col);
        tokenCounts.merge(type, 1, Integer::sum);
        if (type != TokenType.COMMENT)    totalTokens++;
        if (type == TokenType.IDENTIFIER) symbolTable.record(lexeme, ln, col);
        if (type == TokenType.ERROR)      errorHandler.classifyToken(t);
        return t;
    }

    public int          getTotalTokens()     { return totalTokens;    }
    public int          getCommentsRemoved() { return commentsRemoved; }
    public SymbolTable  getSymbolTable()     { return symbolTable;    }
    public ErrorHandler getErrorHandler()    { return errorHandler;   }

    public void printStatistics() {
        System.out.println("\n========== JFLEX SCANNER STATISTICS ==========");
        System.out.printf("Total tokens (excl. comments) : %d%n", totalTokens);
        System.out.printf("Lines processed                : %d%n", yyline + 1);
        System.out.printf("Comments removed               : %d%n", commentsRemoved);
        System.out.println("\nToken counts by type:");
        tokenCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    if (e.getKey() != TokenType.COMMENT)
                        System.out.printf("  %-12s : %d%n", e.getKey(), e.getValue());
                });
        System.out.println("===============================================\n");
    }
%}

/* ---- Macros ---- */
WhiteSpace  = [ \t\r\n]+
Digit       = [0-9]
Upper       = [A-Z]
Lower_      = [a-z0-9_]
IntPart     = {Digit}+
DecPart     = "."{Digit}{1,6}
ExpPart     = [eE][+\-]?{Digit}+
IntLit      = {IntPart}
FloatLit    = {IntPart}{DecPart}({ExpPart})?
Ident       = {Upper}{Lower_}{0,30}
Keyword     = "start"|"finish"|"loop"|"condition"|"declare"|"output"|"input"|"function"|"return"|"break"|"continue"|"else"
BoolLit     = "true"|"false"
StrLit      = \"([^\"\\\n]|\\[\"\\ntr])*\"
LineComment = "##"[^\n]*

%state MLCOMMENT

%%

/* ---- Multi-line comment state ---- */
<MLCOMMENT> {
    "*#"    { commentsRemoved++; yybegin(YYINITIAL); return token(TokenType.COMMENT, yytext()); }
    [^*#]+  { }
    "*"     { }
    "#"     { }
    <<EOF>> { yybegin(YYINITIAL); return token(TokenType.ERROR, "#* unclosed comment"); }
}

/* ---- Normal scanning ---- */
<YYINITIAL> {

    /* 1. Multi-line comment open */
    "#*"          { yybegin(MLCOMMENT); }

    /* 2. Single-line comment */
    {LineComment} { commentsRemoved++; return token(TokenType.COMMENT, yytext()); }

    /* 3. Keywords - checked before identifiers */
    {Keyword}     { return token(TokenType.KEYWORD,    yytext()); }

    /* 4. Boolean literals - checked before identifiers */
    {BoolLit}     { return token(TokenType.BOOLEAN,    yytext()); }

    /* 5. Valid identifier (uppercase start, max 31 chars) */
    {Ident}       { return token(TokenType.IDENTIFIER, yytext()); }

    /* Identifier too long */
    {Upper}{Lower_}{31}{Lower_}+ { return token(TokenType.ERROR, yytext()); }

    /* Lowercase start - not keyword or boolean - error */
    [a-z]{Lower_}* { return token(TokenType.ERROR, yytext()); }

    /* 6. Float - must be before integer */
    {FloatLit}    { return token(TokenType.FLOAT,   yytext()); }

    /* 7. Integer */
    {IntLit}      { return token(TokenType.INTEGER, yytext()); }

    /* Malformed floats */
    {IntPart}"."  { return token(TokenType.ERROR, yytext()); }
    "."{Digit}+   { return token(TokenType.ERROR, yytext()); }

    /* 8. String literal */
    {StrLit}      { return token(TokenType.STRING, yytext()); }

    /* Unterminated string */
    \"[^\"\n]*    { return token(TokenType.ERROR, yytext()); }

    /* Whitespace - skip */
    {WhiteSpace}  { }

    /* Everything else - error */
    [^]           { return token(TokenType.ERROR, yytext()); }
}
