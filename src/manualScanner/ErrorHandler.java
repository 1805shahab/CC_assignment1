package manualScanner;

import java.util.ArrayList;
import java.util.List;

/**
 * ErrorHandler - detects, reports, and recovers from lexical errors.
 *
 * Error Types Detected:
 *   1. INVALID_CHARACTER    - @, $, ^, etc.
 *   2. MALFORMED_LITERAL    - 3., .14, 1.2345678, unterminated strings
 *   3. INVALID_IDENTIFIER   - wrong start char, exceeds 31 chars
 *   4. UNCLOSED_COMMENT     - #* never closed
 *   5. UNTERMINATED_STRING  - " never closed
 *
 * Error Recovery:
 *   - Skips invalid token and continues scanning
 *   - Never stops at first error
 *   - Collects and reports ALL errors found
 */
public class ErrorHandler {

    public static class LexicalError {
        public final String errorType;
        public final int    line;
        public final int    col;
        public final String lexeme;
        public final String reason;

        public LexicalError(String errorType, int line, int col,
                            String lexeme, String reason) {
            this.errorType = errorType;
            this.line      = line;
            this.col       = col;
            this.lexeme    = lexeme;
            this.reason    = reason;
        }

        @Override
        public String toString() {
            return String.format(
                "[ERROR] Type: %-25s | Line: %-4d Col: %-4d | Lexeme: %-20s | Reason: %s",
                errorType, line, col, "\"" + lexeme + "\"", reason);
        }
    }

    private final List<LexicalError> errors = new ArrayList<>();

    /* ------------------------------------------------------------------ */
    /*  Specific error reporters                                            */
    /* ------------------------------------------------------------------ */

    public void invalidCharacter(int line, int col, String lexeme) {
        add("INVALID_CHARACTER", line, col, lexeme,
            "Character '" + lexeme + "' is not part of the language alphabet");
    }

    public void malformedLiteral(int line, int col, String lexeme, String detail) {
        add("MALFORMED_LITERAL", line, col, lexeme, detail);
    }

    public void invalidIdentifier(int line, int col, String lexeme, String detail) {
        add("INVALID_IDENTIFIER", line, col, lexeme, detail);
    }

    public void unclosedComment(int line, int col, String lexeme) {
        add("UNCLOSED_COMMENT", line, col, lexeme,
            "Multi-line comment opened but never closed");
    }

    public void unterminatedString(int line, int col, String lexeme) {
        add("UNTERMINATED_STRING", line, col, lexeme,
            "String literal not closed before end of line or file");
    }

    /* ------------------------------------------------------------------ */
    /*  Generic add                                                         */
    /* ------------------------------------------------------------------ */

    public void add(String errorType, int line, int col,
                    String lexeme, String reason) {
        errors.add(new LexicalError(errorType, line, col, lexeme, reason));
    }

    /* ------------------------------------------------------------------ */
    /*  Classify an ERROR token - called automatically during scanning     */
    /* ------------------------------------------------------------------ */

    public void classifyToken(Token t) {
        if (t.type != TokenType.ERROR) return;

        String lex = t.lexeme;
        if (lex.isEmpty()) return;

        char first = lex.charAt(0);

        if (lex.startsWith("#*")) {
            unclosedComment(t.line, t.column, lex);

        } else if (lex.startsWith("\"")) {
            unterminatedString(t.line, t.column, lex);

        } else if (Character.isLetter(first)) {
            if (lex.length() > 31) {
                invalidIdentifier(t.line, t.column, lex,
                    "Exceeds maximum length of 31 characters (length=" + lex.length() + ")");
            } else if (Character.isLowerCase(first)) {
                invalidIdentifier(t.line, t.column, lex,
                    "Identifier must begin with an uppercase letter (A-Z)");
            } else {
                invalidIdentifier(t.line, t.column, lex,
                    "Invalid identifier format");
            }

        } else if (Character.isDigit(first) || first == '.') {
            if (lex.endsWith(".")) {
                malformedLiteral(t.line, t.column, lex,
                    "Missing digits after decimal point — '3.' is invalid, use '3.0'");
            } else if (lex.startsWith(".")) {
                malformedLiteral(t.line, t.column, lex,
                    "Missing digits before decimal point — '.14' is invalid, use '0.14'");
            } else {
                malformedLiteral(t.line, t.column, lex,
                    "Too many decimal digits — maximum 6 allowed after decimal point");
            }

        } else {
            invalidCharacter(t.line, t.column, lex);
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Query / Reporting                                                   */
    /* ------------------------------------------------------------------ */

    public boolean hasErrors()            { return !errors.isEmpty(); }
    public int     errorCount()           { return errors.size();     }
    public List<LexicalError> getErrors() { return errors;            }

    public void printErrors() {
        System.out.println("\n============== LEXICAL ERRORS ==============");
        if (errors.isEmpty()) {
            System.out.println("  No errors found.");
        } else {
            System.out.println("  Total errors: " + errors.size());
            System.out.println();
            errors.forEach(System.out::println);
        }
        System.out.println("============================================\n");
    }
}