package jflexScanner;
import java.util.*;

/**
 * Symbol Table – stores every identifier seen during scanning.
 * Tracks: name, inferred type (always "unknown" at lex phase),
 * first occurrence (line/col), and how many times it appears.
 */
public class SymbolTable {

    public static class Entry {
        public final String name;
        public String type;          // filled in later by parser; "unknown" for now
        public final int firstLine;
        public final int firstCol;
        public int frequency;

        public Entry(String name, int firstLine, int firstCol) {
            this.name      = name;
            this.type      = "unknown";
            this.firstLine = firstLine;
            this.firstCol  = firstCol;
            this.frequency = 1;
        }

        @Override
        public String toString() {
            return String.format("  %-30s | %-10s | Line: %-4d Col: %-4d | Freq: %d",
                    name, type, firstLine, firstCol, frequency);
        }
    }

    // Preserve insertion order for predictable printing
    private final LinkedHashMap<String, Entry> table = new LinkedHashMap<>();

    /** Record an identifier occurrence. */
    public void record(String name, int line, int col) {
        if (table.containsKey(name)) {
            table.get(name).frequency++;
        } else {
            table.put(name, new Entry(name, line, col));
        }
    }

    /** Look up an entry (returns null if not found). */
    public Entry lookup(String name) {
        return table.get(name);
    }

    /** Update the type of an identifier (useful later). */
    public void setType(String name, String type) {
        Entry e = table.get(name);
        if (e != null) e.type = type;
    }

    /** Print the full symbol table. */
    public void print() {
        System.out.println("\n============== SYMBOL TABLE ==============");
        System.out.printf("  %-30s | %-10s | %-16s | %s%n",
                "Name", "Type", "First Occurrence", "Frequency");
        System.out.println("  " + "-".repeat(70));
        if (table.isEmpty()) {
            System.out.println("  (empty)");
        } else {
            table.values().forEach(System.out::println);
        }
        System.out.println("==========================================\n");
    }

    /** How many unique identifiers are stored. */
    public int size() {
        return table.size();
    }
}