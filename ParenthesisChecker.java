import java.io.*;
import java.util.*;

class Bracket {
    char ch;        // the bracket character itself, e.g. '(' or '{'
    int line, col;  // position of that bracket in the text

    // Constructor: runs when we do new Bracket(...), fills in the values
    Bracket(char ch, int line, int col) {
        this.ch = ch;
        this.line = line;
        this.col = col;
    }

    public String toString() {
        return "'" + ch + "' at line " + line + ", col " + col;
    }
}

// ---------------------------------------------------------------
// MyStack: our own hand-made stack (LIFO = Last In, First Out)
// built using a linked list. We did NOT use Java's built-in Stack.
// Think of a pile of plates: you add and remove only from the top.
// ---------------------------------------------------------------
class MyStack {

    // Node = one box in the linked list. It holds a Bracket and
    // an arrow (next) pointing to the node below it.
    static class Node {
        Bracket data;  // the value stored in this node
        Node next;     // the node below this one (null if this is the last)

        Node(Bracket data) {
            this.data = data;
        }
    }

    Node top = null;  // points to the top node; null means stack is empty
    int count = 0;    // how many items are currently in the stack

    // PUSH: add a bracket on the top of the stack
    void push(Bracket b) {
        Node n = new Node(b);  // make a new node holding the bracket
        n.next = top;          // new node points to the old top
        top = n;               // new node becomes the top
        count++;
    }

    // POP: remove the top item and return it
    Bracket pop() {
        if (top == null) {     // nothing to remove
            return null;
        }
        Bracket b = top.data;  // save the top value so we can return it
        top = top.next;        // move top down by one node
        count--;
        return b;
    }

    // PEEK: look at the top item WITHOUT removing it
    Bracket peek() {
        if (top == null) {
            return null;
        }
        return top.data;
    }

    // true if there is nothing in the stack
    boolean isEmpty() {
        return top == null;
    }

    // number of items in the stack
    int size() {
        return count;
    }

    // empty the whole stack at once
    void clear() {
        top = null;
        count = 0;
    }

    // Builds a printable picture of the stack, used in step-by-step trace
    String display() {
        if (top == null) {
            return "[ empty ]";
        }
        String s = "[ ";
        Node temp = top;           // start from the top
        while (temp != null) {     // walk down till the end of the list
            s = s + temp.data.ch + " ";
            temp = temp.next;
        }
        return s + "] (top is on the left)";
    }
}

// ---------------------------------------------------------------
// Result: a small box to return TWO things from the check:
// whether it was balanced (ok) and a message explaining why (msg).
// A Java method can return only one thing, so we wrap both here.
// ---------------------------------------------------------------
class Result {
    boolean ok;  // true = balanced, false = error
    String msg;  // the explanation message

    Result(boolean ok, String msg) {
        this.ok = ok;
        this.msg = msg;
    }
}

// ---------------------------------------------------------------
// Checker: the brain of the program. Contains the algorithm.
// All methods are static, so we call them like Checker.check(...)
// without creating an object.
// ---------------------------------------------------------------
class Checker {

    // is this character an opening bracket?
    static boolean isOpen(char c) {
        return c == '(' || c == '{' || c == '[';
    }

    // is this character a closing bracket?
    static boolean isClose(char c) {
        return c == ')' || c == '}' || c == ']';
    }

    // do these two brackets form a correct pair? e.g. '(' with ')'
    static boolean matches(char open, char close) {
        if (open == '(' && close == ')') return true;
        if (open == '{' && close == '}') return true;
        if (open == '[' && close == ']') return true;
        return false;
    }

    // given an opening bracket, tell which closing bracket was expected
    // (used only to write a helpful error message)
    static char closeFor(char open) {
        if (open == '(') return ')';
        if (open == '{') return '}';
        return ']';
    }

    // MAIN ALGORITHM
    // text      = the code/expression to check
    // showSteps = if true, print every push/pop (used in the trace option)
    static Result check(String text, boolean showSteps) {
        MyStack stack = new MyStack();  // stack that holds the unmatched opening brackets
        int line = 1;   // current line number (starts at 1)
        int col = 0;    // current column number (reset on every new line)
        int step = 0;   // step counter for the trace output

        // These flags remember if we are currently INSIDE something where
        // brackets must be ignored (comments, strings, characters).
        boolean lineComment = false;   // inside  // ... comment
        boolean blockComment = false;  // inside  /* ... */ comment
        boolean inString = false;      // inside  "..."
        boolean inChar = false;        // inside  '...'

        // go through the text one character at a time
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);   // current character

            // 'next' = the character after this one (needed to detect // and /* */)
            char next = '\0';          // '\0' means "nothing"
            if (i + 1 < text.length()) {   // make sure we don't go past the end
                next = text.charAt(i + 1);
            }

            // New line: increase line number, reset column.
            // A // comment ends at the end of its line, so reset that flag too.
            if (c == '\n') {
                line++;
                col = 0;
                lineComment = false;
                continue;   // skip to next character
            }
            col++;  // every normal character moves the column forward

            // ----- If we are inside something, ignore brackets -----

            // inside a // comment: ignore everything till end of line
            if (lineComment) {
                continue;
            }
            // inside a /* */ comment: ignore everything until we see */
            if (blockComment) {
                if (c == '*' && next == '/') {
                    blockComment = false;
                    i++;     // skip the '/' as well
                    col++;
                }
                continue;
            }
            // inside a string: ignore everything until the closing quote
            if (inString) {
                if (c == '\\') {      // backslash = escape, e.g. \" is NOT the end
                    i++;              // skip the escaped character
                    col++;
                } else if (c == '"') {
                    inString = false; // string ends here
                }
                continue;
            }
            // inside a char literal like '(' : same idea as string
            if (inChar) {
                if (c == '\\') {
                    i++;
                    col++;
                } else if (c == '\'') {
                    inChar = false;
                }
                continue;
            }

            // ----- Check if a comment / string / char is STARTING here -----

            if (c == '/' && next == '/') {   // start of // comment
                lineComment = true;
                i++;     // skip the second '/'
                col++;
                continue;
            }
            if (c == '/' && next == '*') {   // start of /* comment
                blockComment = true;
                i++;     // skip the '*'
                col++;
                continue;
            }
            if (c == '"') {    // start of a string
                inString = true;
                continue;
            }
            if (c == '\'') {   // start of a char literal
                inChar = true;
                continue;
            }

            // ----- The actual bracket logic -----

            if (isOpen(c)) {
                // Opening bracket: remember it by pushing on the stack
                stack.push(new Bracket(c, line, col));
                if (showSteps) {
                    step++;
                    System.out.println("Step " + step + ": " + c + " -> PUSH | " + stack.display());
                }
            } else if (isClose(c)) {
                // Closing bracket: it must match the most recent unclosed opening one

                // Case 1: stack is empty -> a closing bracket with no opening
                if (stack.isEmpty()) {
                    if (showSteps) {
                        step++;
                        System.out.println("Step " + step + ": " + c + " -> ERROR (stack is empty)");
                    }
                    return new Result(false, "Extra closing '" + c + "' at line " + line
                            + ", col " + col + ". There is no opening bracket for it.");
                }
                // take the latest opening bracket off the stack
                Bracket open = stack.pop();

                // Case 2: the pair is wrong, like ( closed by ]
                if (!matches(open.ch, c)) {
                    if (showSteps) {
                        step++;
                        System.out.println("Step " + step + ": " + c + " -> MISMATCH");
                    }
                    return new Result(false, "Mismatch: found '" + c + "' at line " + line
                            + ", col " + col + " but expected '" + closeFor(open.ch)
                            + "' to close " + open);
                }
                // Case 3: correct pair, nothing else to do, it is already popped
                if (showSteps) {
                    step++;
                    System.out.println("Step " + step + ": " + c + " -> POP  | " + stack.display());
                }
            }
        }

        // ----- The loop is over. Now check for leftover problems. -----

        if (blockComment) {   // a /* was opened but */ never came
            return new Result(false, "Block comment was never closed.");
        }
        if (inString) {       // a " was opened but never closed
            return new Result(false, "String was never closed.");
        }
        // If the stack still has items, those opening brackets were never closed
        if (!stack.isEmpty()) {
            return new Result(false, "Unclosed " + stack.peek() + ". Total unclosed brackets: " + stack.size());
        }
        // Stack is empty and nothing went wrong -> everything matched
        return new Result(true, "Balanced. All brackets are matched properly.");
    }

    // Counts how many of each bracket type appear (menu option 5).
    // Note: this simply counts every character, it does not skip
    // comments or strings.
    static void stats(String text) {
        int[] open = new int[3];   // open[0] for (, open[1] for {, open[2] for [
        int[] close = new int[3];  // close[0] for ), close[1] for }, close[2] for ]
        String o = "({[";          // opening brackets, same order as above
        String cl = ")}]";         // closing brackets, same order

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int a = o.indexOf(c);   // position of c in "({[" or -1 if not found
            int b = cl.indexOf(c);  // position of c in ")}]" or -1 if not found
            if (a != -1) open[a]++;
            if (b != -1) close[b]++;
        }

        // print the counts for each pair
        for (int i = 0; i < 3; i++) {
            System.out.println(o.charAt(i) + " " + cl.charAt(i) + "  opening: " + open[i] + "  closing: " + close[i]);
        }
    }
}

// ---------------------------------------------------------------
// Main class: the menu and user interaction.
// The file name must be ParenthesisChecker.java because this
// class is public.
// ---------------------------------------------------------------
public class ParenthesisChecker {

    // One Scanner shared by all methods, reads from the keyboard
    static Scanner sc = new Scanner(System.in);

    // Program starts here
    public static void main(String[] args) {
        System.out.println("---- Parenthesis Syntax Checker ----");

        int choice = 0;
        // keep showing the menu until the user picks 7 (Exit)
        while (choice != 7) {
            System.out.println();
            System.out.println("1. Check a single expression");
            System.out.println("2. Check multi-line code (type END on a new line to finish)");
            System.out.println("3. Check a file");
            System.out.println("4. Step by step trace");
            System.out.println("5. Bracket count");
            System.out.println("6. Run test cases");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");

            // Read the choice as text and convert to a number.
            // If the user types letters, parseInt throws an error; we catch it
            // and set choice = 0 so it shows "Invalid choice".
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = 0;
            }

            // call the right method for the chosen option
            if (choice == 1) {
                checkOne(false);      // normal check, no steps
            } else if (choice == 2) {
                checkMany();
            } else if (choice == 3) {
                checkFile();
            } else if (choice == 4) {
                checkOne(true);       // same check but print every step
            } else if (choice == 5) {
                System.out.print("Enter expression: ");
                Checker.stats(sc.nextLine());
            } else if (choice == 6) {
                runTests();
            } else if (choice == 7) {
                System.out.println("Bye!");
            } else {
                System.out.println("Invalid choice, try again.");
            }
        }
    }

    // Prints the result nicely with [OK] or [ERROR]
    static void show(Result r) {
        if (r.ok) {
            System.out.println("[OK] " + r.msg);
        } else {
            System.out.println("[ERROR] " + r.msg);
        }
    }

    // Option 1 and 4: read one line and check it
    static void checkOne(boolean showSteps) {
        System.out.print("Enter expression: ");
        String exp = sc.nextLine();
        show(Checker.check(exp, showSteps));
    }

    // Option 2: read many lines until the user types END
    static void checkMany() {
        System.out.println("Enter your code (type END to finish):");
        String all = "";   // all lines joined together
        String line = sc.nextLine();
        while (!line.equals("END")) {
            all = all + line + "\n";   // add the line and a newline (so line numbers work)
            line = sc.nextLine();
        }
        show(Checker.check(all, false));
    }

    // Option 3: read a file from disk and check its contents
    static void checkFile() {
        System.out.print("Enter file name: ");
        String path = sc.nextLine().trim();
        String all = "";
        try {
            BufferedReader br = new BufferedReader(new FileReader(path));
            String line;
            // readLine() gives null at the end of the file
            while ((line = br.readLine()) != null) {
                all = all + line + "\n";
            }
            br.close();   // always close the file after use
        } catch (IOException e) {
            // file not found or could not be read
            System.out.println("[ERROR] Could not read the file: " + e.getMessage());
            return;   // stop here, nothing to check
        }
        show(Checker.check(all, false));
    }

    // Option 6: automatic testing with ready-made inputs
    static void runTests() {
        // the inputs we will test
        String[] inputs = {
            "(a + b) * [c - d]",                   // 1: valid mix
            "{[()]}",                              // 2: valid nesting
            "((a + b)",                            // 3: one ( never closed
            "a + b)",                              // 4: extra )
            "{[(])}",                              // 5: wrong order, mismatch
            "",                                    // 6: empty, nothing to fail
            "System.out.println(\"(\");",          // 7: ( inside a string is ignored
            "int x = (5 + 3; // )",                // 8: ) is in a comment so ( is unclosed
            "if (x > 0) {\n  a[0] = 1;\n}"         // 9: valid multi-line code
        };
        // what the correct answer should be for each input (true = balanced)
        boolean[] expected = {true, true, false, false, false, true, true, false, true};

        int passed = 0;
        for (int i = 0; i < inputs.length; i++) {
            Result r = Checker.check(inputs[i], false);
            // test passes if our program's answer equals the expected answer
            if (r.ok == expected[i]) {
                passed++;
                System.out.println("Test " + (i + 1) + ": PASS - " + r.msg);
            } else {
                System.out.println("Test " + (i + 1) + ": FAIL - " + r.msg);
            }
        }
        System.out.println(passed + " out of " + inputs.length + " tests passed.");
    }
}