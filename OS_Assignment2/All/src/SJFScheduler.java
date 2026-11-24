import java.util.ArrayList;
import java.util.List;

/*
 * Preemptive Shortest-Job-First (= Shortest Remaining Time First).
 * Fixed version of the team's file. What was wrong in the original:
 *   1) Process.isFinished() returned remaining>0 (inverted) -> the while loop never ran, finish times stayed -1
 *   2) finish time was never set: the code did setRemainingTime(time+1) instead of setFinishTime(time+1)
 *   3) the averages added getWaitingTime() into the turnaround sum
 *   4) a tie kept switching processes for nothing (extra context switches); now the running one keeps the CPU
 *   5) after a context switch a shorter process may have arrived -> we re-pick instead of blindly running the old pick
 * Rules: every time unit the process with the shortest REMAINING time runs. A context switch of `csCost` time units
 * is charged whenever the CPU goes to a different process than the previous one (also after a process finishes).
 */
public class SJFScheduler implements Scheduler {
    @Override
    public String getName() { return "Preemptive SJF"; }

    private Process pickShortestRemaining(List<Process> procs, int time, Process prev) {
        Process best = null;
        for (Process p : procs) {
            if (p.getArrivalTime() > time || p.isFinished()) continue;
            if (best == null || better(p, best, prev)) best = p;
        }
        return best;
    }

    private boolean better(Process a, Process b, Process prev) {
        if (a.getRemainingTime() != b.getRemainingTime()) return a.getRemainingTime() < b.getRemainingTime();
        if ((a == prev) != (b == prev)) return a == prev;            // tie: do not preempt for nothing
        if (a.getArrivalTime() != b.getArrivalTime()) return a.getArrivalTime() < b.getArrivalTime();
        return a.getPid().compareTo(b.getPid()) < 0;
    }

    @Override
    public Result run(List<Process> procs, int q, int csCost) {
        if (csCost < 0) throw new IllegalArgumentException("context switch cost cannot be negative");
        int time = 0, totalCs = 0;
        Process prev = null;

        System.out.println("\n=== " + getName() + "  (Q=" + q + " ignored, CS=" + csCost + ") ===");
        System.out.println("Time  | Process  | Ready queue (remaining time)");
        System.out.println("------+----------+----------------------------------------------------------------------");

        while (anyUnfinished(procs)) {
            Process pick = pickShortestRemaining(procs, time, prev);
            if (pick == null) {                                   // nobody has arrived yet
                System.out.printf(Locale_US(), "%-5d | %-8s | %s%n", time, "IDLE", readyList(procs, time, null));
                time++;
                continue;
            }
            if (csCost > 0 && prev != null && pick != prev) {     // pay the context switch, then decide again
                for (int i = 0; i < csCost; i++) {
                    System.out.printf(Locale_US(), "%-5d | %-8s | Context switch saves %s and loads %s%n",
                            time, "CS", prev.getPid(), pick.getPid());
                    time++;
                    totalCs++;
                }
                prev = pick;
                continue;
            }
            pick.setFirstRunTime(time);
            pick.decrementRemainingTime(1);
            System.out.printf(Locale_US(), "%-5d | %-8s | %s%n", time, pick.getPid(), readyList(procs, time, pick));
            time++;
            if (pick.isFinished()) pick.setFinishTime(time);
            prev = pick;
        }
        System.out.printf(Locale_US(), "%-5d | %-8s | Ready: [Empty]%n", time, "");

        Metrics.printTable(procs);
        Metrics.printAverages(procs);
        return new Result(procs, Metrics.avgTat(procs), Metrics.avgWt(procs), Metrics.avgRt(procs), totalCs);
    }

    private static java.util.Locale Locale_US() { return java.util.Locale.US; }

    /** Processes that are waiting (arrived, not finished, not the one running) with their remaining time. */
    private String readyList(List<Process> procs, int time, Process running) {
        List<String> parts = new ArrayList<>();
        for (Process p : procs) {
            if (p != running && p.getArrivalTime() <= time && !p.isFinished())
                parts.add(p.getPid() + " (remaining: " + p.getRemainingTime() + ")");
        }
        return "Ready: " + (parts.isEmpty() ? "[Empty]" : "[" + String.join(", ", parts) + "]");
    }

    private boolean anyUnfinished(List<Process> procs) {
        for (Process p : procs) if (!p.isFinished()) return true;
        return false;
    }
}
