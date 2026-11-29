import java.util.ArrayList;
import java.util.List;

public class TracePrinter {

    private static final String INDENT = " ".repeat(5) + " | " + " ".repeat(8) + " | ";

    private final StringBuilder out = new StringBuilder();

    public void reset() {
        out.setLength(0);
        out.append(String.format("%-5s | %-8s | %s", "Time", "Process", "Tier")).append('\n');
        out.append("-".repeat(6)).append('+').append("-".repeat(10)).append('+').append("-".repeat(40)).append('\n');
    }

    public void row(int time, String label, String tier1, String tier2, String note, List<String> agingNotes) {
        for (String line : agingNotes) out.append(line).append('\n');

        List<String> body = new ArrayList<>();
        if (note != null) body.add(note);
        if (tier1 != null) body.add(tier1);
        if (tier2 != null) body.add(tier2);

        String prefix = String.format("%-5d | %-8s | ", time, label);
        if (body.isEmpty()) {
            out.append(prefix.stripTrailing()).append('\n');
            return;
        }
        out.append(prefix).append(body.get(0)).append('\n');
        for (int i = 1; i < body.size(); i++) {
            out.append(INDENT).append(body.get(i)).append('\n');
        }
    }

    public String text() {
        return out.toString();
    }
}
