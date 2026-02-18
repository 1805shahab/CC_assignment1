1. Language Overview
    Language Name: SMscript
    File Extension: .sm

2. Token Specifications (7 Types)As per the project scope, this scanner recognizes only the following 7 primary token categories
    KEYWORD	
Reserved language constructs like start, loop, condition.
    IDENTIFIER	
User-defined names for variables and functions.
    INTEGER	
Whole number literals, optionally signed.
    FLOAT	
Floating-point numbers with decimal and/or exponent.
    STRING	
Text enclosed in double quotes with escape sequences.
    BOOLEAN	
Logical constants true or false.
    ERROR	
Any sequence that does not match the valid patterns abov

3. Keywords
These are the reserved words for the language:

start, finish, loop, condition, declare, output, input, function, return, break, continue, else.

4. Identifier Rules

Format: Must start with an Uppercase letter (A-Z) followed by up to 30 lowercase letters, digits, or underscores.
Max Length: 31 characters.
Examples: Total_sum (Valid), count (Invalid - lowercase start).

5. Literal Formats

Integer: [+-]?[0-9]+ (e.g., 42, -100).
Float: [+-]?[0-9]+\.[0-9]{1,6} (e.g., 3.14, 1.5e10).
String: "..." supporting \n, \t, \", \\, \r.
Boolean: true or false

6. Operators and Precedence
While these are not returned as separate TokenTypes to satisfy the 7-type limit, the scanner recognizes them as part of expressions:
Precedence: 1. Unary (++, --), 2. Arithmetic (**, *, /), 3. Relational (==, !=), 4. Logical (&&, ||) .

7. Comment Syntax
Single-line: Starts with ##.
Multi-line: Enclosed in #* and *#.

8. Sample Programs
Sample 1: Variable Declaration
Apex
start
  declare My_count = 10
  output My_count
finish


Sample 2: Complex Loop
Apex
start
  loop
    condition (X == 5.5)
      break
  finish
finish


Sample 3: Errors and Comments
Apex
#* This test case
   triggers an error *#
start
  declare 1Invalid = "Hello" ## Starts with a digit
finish

9. Compilation and Execution
Manual Scanner
Compile: javac manualScanner/*.java
Run: java manualScanner.ManualScanner 
JFlex Scanner
Generate: jflex Scanner.flex
Compile: javac jflexScanner/*.java
Run: java jflexScanner.JFlexMain 


10. Team Members
Student 1: Shahab Tariq   23I-0507 
Student 2: Mudassir Sukhera   23I-0017