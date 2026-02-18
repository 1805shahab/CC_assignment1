package manualScanner;

import java.util.*;

public class ManualScanner {

    private final String input;
    private int pos  = 0;
    private int line = 1;
    private int col  = 1;

    // Statistics
    private int totalTokens     = 0;
    private int commentsRemoved = 0;
    private final Map<TokenType, Integer> tokenCounts = new EnumMap<>(TokenType.class);

    // Supporting components
    private final SymbolTable  symbolTable  = new SymbolTable();
    private final ErrorHandler errorHandler = new ErrorHandler();

    private static final Set<String> KEYWORDS = Set.of(
            "start", "finish", "loop", "condition", "declare",
            "output", "input", "function", "return", "break", "continue", "else"
    );

    public ManualScanner(String input) {
        this.input = input;
    }

    /* ---------- HELPERS ---------- */

    private char peek() {
        return pos < input.length() ? input.charAt(pos) : '\0';
    }

    private char advance() {
        char c = peek();
        pos++;
        if (c == '\n') { line++; col = 1; } else { col++; }
        return c;
    }

    private boolean match(String s) {
        return input.startsWith(s, pos);
    }

    private void recordToken(Token t) {
        tokenCounts.merge(t.type, 1, Integer::sum);
        if (t.type != TokenType.COMMENT) totalTokens++;
        if (t.type == TokenType.IDENTIFIER) symbolTable.record(t.lexeme, t.line, t.column);
        if (t.type == TokenType.ERROR)      errorHandler.classifyToken(t);
    }

    /* ---------- MAIN SCAN ---------- */

    public List<Token> scan() {
        List<Token> tokens = new ArrayList<>();

        while (pos < input.length()) {

            char c = peek();

            /* WHITESPACE - skip */
            if (Character.isWhitespace(c)) {
                advance();
                continue;
            }

            int startLine = line;
            int startCol  = col;

            /* MULTI-LINE COMMENT: #* ... *# */
            if (match("#*")) {
                StringBuilder sb = new StringBuilder();
                sb.append(advance()); // #
                sb.append(advance()); // *
                boolean closed = false;

                while (pos < input.length()) {
                    if (match("*#")) {
                        sb.append(advance()); // *
                        sb.append(advance()); // #
                        closed = true;
                        break;
                    }
                    sb.append(advance());
                }

                if (!closed) {
                    Token t = new Token(TokenType.ERROR, sb.toString(), startLine, startCol);
                    tokens.add(t);
                    recordToken(t);
                } else {
                    commentsRemoved++;
                    Token t = new Token(TokenType.COMMENT, sb.toString(), startLine, startCol);
                    recordToken(t);
                }
                continue;
            }

            /* SINGLE-LINE COMMENT: ##... */
            if (match("##")) {
                StringBuilder sb = new StringBuilder();
                while (peek() != '\n' && peek() != '\0') sb.append(advance());
                commentsRemoved++;
                Token t = new Token(TokenType.COMMENT, sb.toString(), startLine, startCol);
                recordToken(t);
                continue;
            }

            /* STRING LITERAL */
            if (c == '"') {
                StringBuilder sb = new StringBuilder();
                sb.append(advance()); // opening "
                boolean valid = true;

                while (peek() != '"' && peek() != '\0') {
                    if (peek() == '\\') {
                        sb.append(advance()); // backslash
                        char esc = peek();
                        if ("\"\\ntr".indexOf(esc) < 0) valid = false;
                        sb.append(advance());
                    } else if (peek() == '\n') {
                        valid = false;
                        break;
                    } else {
                        sb.append(advance());
                    }
                }

                if (peek() == '"') sb.append(advance());
                else valid = false;

                Token t = new Token(valid ? TokenType.STRING : TokenType.ERROR,
                        sb.toString(), startLine, startCol);
                tokens.add(t);
                recordToken(t);
                continue;
            }

            /* NUMBER: INTEGER or FLOAT (unsigned only — +/- are skipped as operators) */
            if (Character.isDigit(c)) {
                int start = pos;

                int digitsBefore = 0;
                while (Character.isDigit(peek())) { advance(); digitsBefore++; }

                boolean isFloat = false;

                // Decimal part
                if (peek() == '.') {
                    isFloat = true;
                    advance(); // consume '.'

                    int digitsAfter = 0;
                    while (Character.isDigit(peek()) && digitsAfter < 6) {
                        advance(); digitsAfter++;
                    }
                    // Too many decimal digits
                    if (Character.isDigit(peek())) {
                        while (Character.isDigit(peek())) advance();
                        Token t = new Token(TokenType.ERROR,
                                input.substring(start, pos), startLine, startCol);
                        tokens.add(t);
                        recordToken(t);
                        continue;
                    }
                    if (digitsAfter == 0) {
                        Token t = new Token(TokenType.ERROR,
                                input.substring(start, pos), startLine, startCol);
                        tokens.add(t);
                        recordToken(t);
                        continue;
                    }
                }

                // Exponent part
                if (peek() == 'e' || peek() == 'E') {
                    isFloat = true;
                    advance();
                    if (peek() == '+' || peek() == '-') advance();

                    int expDigits = 0;
                    while (Character.isDigit(peek())) { advance(); expDigits++; }

                    if (expDigits == 0) {
                        Token t = new Token(TokenType.ERROR,
                                input.substring(start, pos), startLine, startCol);
                        tokens.add(t);
                        recordToken(t);
                        continue;
                    }
                }

                Token t = new Token(isFloat ? TokenType.FLOAT : TokenType.INTEGER,
                        input.substring(start, pos), startLine, startCol);
                tokens.add(t);
                recordToken(t);
                continue;
            }

            /* IDENTIFIER / KEYWORD / BOOLEAN */
            if (Character.isLetter(c)) {
                int start     = pos;
                char firstChar = advance();

                while (Character.isLowerCase(peek()) ||
                        Character.isDigit(peek()) ||
                        peek() == '_') {
                    advance();
                }

                String lexeme = input.substring(start, pos);
                TokenType type;

                if (lexeme.length() > 31) {
                    type = TokenType.ERROR;
                } else if (KEYWORDS.contains(lexeme)) {
                    type = TokenType.KEYWORD;
                } else if (lexeme.equals("true") || lexeme.equals("false")) {
                    type = TokenType.BOOLEAN;
                } else if (Character.isUpperCase(firstChar)) {
                    type = TokenType.IDENTIFIER;
                } else {
                    type = TokenType.ERROR;
                }

                Token t = new Token(type, lexeme, startLine, startCol);
                tokens.add(t);
                recordToken(t);
                continue;
            }

            /* OPERATORS & PUNCTUATORS - skip silently (not in our 7 token types) */
            if ("+-*/%<>!=&|(){}[],.;:'".indexOf(c) >= 0) {
                advance();
                continue;
            }

            /* UNKNOWN CHARACTER - error */
            Token t = new Token(TokenType.ERROR,
                    String.valueOf(advance()), startLine, startCol);
            tokens.add(t);
            recordToken(t);
        }

        return tokens;
    }

    /* ---------- STATISTICS ---------- */

    public void printStatistics() {
        System.out.println("\n========== SCANNER STATISTICS ==========");
        System.out.println("Total tokens (excl. comments) : " + totalTokens);
        System.out.println("Lines processed               : " + line);
        System.out.println("Comments removed              : " + commentsRemoved);
        System.out.println("\nToken counts by type:");
        tokenCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    if (e.getKey() != TokenType.COMMENT)
                        System.out.printf("  %-12s : %d%n", e.getKey(), e.getValue());
                });
        System.out.println("=========================================\n");
    }

    public SymbolTable  getSymbolTable()  { return symbolTable;  }
    public ErrorHandler getErrorHandler() { return errorHandler; }

    /* ---------- MAIN ---------- */

    public static void main(String[] args) throws Exception {
        // 1. Send all output to the required file
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream("tests/TestResults.txt",true)));

        // 2. Use relative paths so it works on any computer
        String[] testFiles = {
            "tests/test1.lang",
            "tests/test2.lang",
            "tests/test3.lang",
            "tests/test4.lang",
            "tests/test5.lang"
        };
    	

        for (String filePath : testFiles) {
            System.out.println("\n==========================================");
            System.out.println("Scanning: " + filePath);
            System.out.println("==========================================");

            // Read file content
            String code = new String(java.nio.file.Files.readAllBytes(
                    java.nio.file.Paths.get(filePath)));

            ManualScanner scanner = new ManualScanner(code);
            List<Token> tokens = scanner.scan();

            System.out.println("========== TOKENS ==========");
            tokens.forEach(System.out::println);

            scanner.printStatistics();
            scanner.getSymbolTable().print();
            scanner.getErrorHandler().printErrors();
        }
    }}