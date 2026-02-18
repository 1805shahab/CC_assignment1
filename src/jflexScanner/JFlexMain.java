package jflexScanner;

import java.io.*;
import java.util.*;

public class JFlexMain {

	public static void main(String[] args) throws Exception {
	    // Send all output to the required file
	    System.setOut(new java.io.PrintStream(new java.io.FileOutputStream("tests/TestResults.txt",true)));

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

            File f = new File(filePath);
            if (!f.exists()) {
                System.out.println("File not found: " + filePath + " - skipping.");
                continue;
            }

            Reader reader = new FileReader(f);

            Yylex lexer = new Yylex(reader);
            List<Token> tokens = new ArrayList<>();

            Token t;
            while ((t = lexer.yylex()) != null) {
                tokens.add(t);
            }

            System.out.println("========== JFLEX TOKENS ==========");
            tokens.forEach(System.out::println);

            lexer.printStatistics();
            lexer.getSymbolTable().print();
            lexer.getErrorHandler().printErrors();

            reader.close();
        }
    }
}