import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.StringJoiner;

public class TierQueue {

    private static final int AGING_STEP = 4;

    private final LinkedList<Process> tier1 = new LinkedList<>();
    private final List<Process> tier2 = new ArrayList<>();

    private final Comparator<Process> tier2Order = Comparator
            .comparingInt(Process::getEffectivePriority)
            .thenComparingInt(p -> p.tier2EntryTime)
            .thenComparingInt(Process::getArrivalTime)
            .thenComparing(Process::getPid);

    public void addNew(Process p) {
        p.tier2EntryTime = -1;
        p.setEffectivePriority(p.getPriority());
        tier1.addLast(p);
    }

    public void demote(Process p, int now) {
        p.tier2EntryTime = now;
        tier2.add(p);
    }

    public boolean hasTier1() {
        return !tier1.isEmpty();
    }

    public boolean isEmpty() {
        return tier1.isEmpty() && tier2.isEmpty();
    }

    public int tier2Size() {
        return tier2.size();
    }

    public Process takeFromTier1() {
        return tier1.removeFirst();
    }

    public Process takeFromTier2(int now) {
        refresh(now);
        Process best = tier2.get(0);
        for (Process p : tier2) {
            if (tier2Order.compare(p, best) < 0) best = p;
        }
        tier2.remove(best);
        return best;
    }

    public void refresh(int now) {
        for (Process p : tier2) {
            int waited = now - p.tier2EntryTime;
            p.setEffectivePriority(p.getPriority() - waited / AGING_STEP);
        }
    }

    public List<String> agingNotes(int now) {
        List<String> notes = new ArrayList<>();
        for (Process p : tier2) {
            int waited = now - p.tier2EntryTime;
            int boost = waited / AGING_STEP;
            String line = p.getPid() + ": Waited from T=" + p.tier2EntryTime + " to T=" + now + " (" + waited + " units). ";
            if (boost > 0) {
                line += "Aging: floor(" + waited + "/" + AGING_STEP + ") = " + boost + ". Effective Priority = "
                        + p.getPriority() + " - " + boost + " = " + p.getEffectivePriority();
            } else {
                line += "Effective Priority = " + p.getEffectivePriority();
            }
            notes.add(line);
        }
        return notes;
    }

    public String tier1Line() {
        return "Tier 1: " + describe(tier1);
    }

    public String tier2Line() {
        return "Tier 2: " + describe(tier2);
    }

    private String describe(Collection<Process> group) {
        if (group.isEmpty()) return "[Empty]";
        StringJoiner joiner = new StringJoiner(", ", "[", "]");
        for (Process p : group) joiner.add(p.traceFormat());
        return joiner.toString();
    }
}
