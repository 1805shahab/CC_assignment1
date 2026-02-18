package manualScanner;

import java.util.LinkedHashMap;

public class SymbolTable {

    public static class Entry {
        public final String name;
        public String type;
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

    private final LinkedHashMap<String, Entry> table = new LinkedHashMap<>();

    public void record(String name, int line, int col) {
        if (table.containsKey(name)) {
            table.get(name).frequency++;
        } else {
            table.put(name, new Entry(name, line, col));
        }
    }

    public Entry lookup(String name) {
        return table.get(name);
    }

    public void setType(String name, String type) {
        Entry e = table.get(name);
        if (e != null) e.type = type;
    }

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

    public int size() {
        return table.size();
    }
}