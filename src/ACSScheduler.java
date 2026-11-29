import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ACSScheduler implements Scheduler {

    private final TracePrinter printer = new TracePrinter();

    @Override
    public String getName() {
        return "Adaptive Container Scheduler (ACS)";
    }

    public String getTrace() {
        return printer.text();
    }

    @Override
    public Result run(List<Process> procs, int q, int csCost) {
        if (q <= 0) throw new IllegalArgumentException("quantum must be greater than 0");
        if (csCost < 0) throw new IllegalArgumentException("context switch cost cannot be negative");

        printer.reset();

        List<Process> byArrival = new ArrayList<>(procs);
        byArrival.sort(Comparator.comparingInt(Process::getArrivalTime));

        TierQueue queues = new TierQueue();
        Process running = null;
        Process loading = null;
        Process lastRan = null;
        boolean runningFromTier2 = false;
        boolean switchJustEnded = false;
        int csLeft = 0;
        int sliceUsed = 0;
        int nextArrival = 0;
        int finished = 0;
        int totalCs = 0;
        int time = 0;

        while (finished < byArrival.size()) {
            boolean arrived = false;
            while (nextArrival < byArrival.size() && byArrival.get(nextArrival).getArrivalTime() <= time) {
                queues.addNew(byArrival.get(nextArrival));
                nextArrival++;
                arrived = true;
            }

            boolean needsPick = running == null && loading == null && !queues.isEmpty();
            boolean fromTier2 = needsPick && !queues.hasTier1();

            List<String> agingNotes = new ArrayList<>();
            if (fromTier2) {
                queues.refresh(time);
                if (queues.tier2Size() > 1) agingNotes = queues.agingNotes(time);
            }

            String tier1Text = null;
            String tier2Text = null;
            if (needsPick || arrived || switchJustEnded) {
                tier1Text = queues.tier1Line();
                tier2Text = queues.tier2Line();
            }

            String switchNote = null;
            if (needsPick) {
                Process chosen = fromTier2 ? queues.takeFromTier2(time) : queues.takeFromTier1();
                if (lastRan != null && lastRan != chosen && csCost > 0) {
                    switchNote = lastRan.getRemainingTime() == 0
                            ? "Context switch loads " + chosen.getPid()
                            : "Context switch saves " + lastRan.getPid() + " and loads " + chosen.getPid();
                    loading = chosen;
                    runningFromTier2 = fromTier2;
                    csLeft = csCost;
                } else {
                    running = chosen;
                    runningFromTier2 = fromTier2;
                    sliceUsed = 0;
                }
            }

            String label;
            boolean ranProcess = false;
            switchJustEnded = false;

            if (loading != null) {
                label = "CS";
                totalCs++;
                csLeft--;
                if (csLeft == 0) {
                    running = loading;
                    loading = null;
                    sliceUsed = 0;
                    switchJustEnded = true;
                }
            } else if (running != null) {
                label = running.getPid();
                running.setFirstRunTime(time);
                running.decrementRemainingTime(1);
                sliceUsed++;
                ranProcess = true;
            } else {
                label = "IDLE";
            }

            printer.row(time, label, tier1Text, tier2Text, switchNote, agingNotes);
            time++;

            if (ranProcess) {
                if (running.getRemainingTime() == 0) {
                    running.setFinishTime(time);
                    finished++;
                    lastRan = running;
                    running = null;
                } else if (!runningFromTier2 && sliceUsed == q) {
                    queues.demote(running, time);
                    lastRan = running;
                    running = null;
                }
            }
        }

        printer.row(time, "", queues.tier1Line(), queues.tier2Line(), null, new ArrayList<>());

        System.out.println("\n=== " + getName() + "  (Q=" + q + ", CS=" + csCost + ") ===");
        System.out.print(printer.text());
        printTable(procs);

        int n = procs.size();
        double sumTat = 0;
        double sumWt = 0;
        double sumRt = 0;
        for (Process p : procs) {
            sumTat += p.getTurnaroundTime();
            sumWt += p.getWaitingTime();
            sumRt += p.getResponseTime();
        }
        double avgTat = n == 0 ? 0 : sumTat / n;
        double avgWt = n == 0 ? 0 : sumWt / n;
        double avgRt = n == 0 ? 0 : sumRt / n;

        System.out.printf("%nAverage Turnaround Time: %.2f time units%n", avgTat);
        System.out.printf("Average Waiting Time: %.2f time units%n", avgWt);
        System.out.printf("Average Response Time: %.2f time units%n", avgRt);

        return new Result(procs, avgTat, avgWt, avgRt, totalCs);
    }

    private void printTable(List<Process> procs) {
        System.out.println("\nProcess | Arrival Time | Finish Time | Turnaround Time | Waiting Time | Response Time");
        for (Process p : procs) {
            System.out.printf("%s | %d | %d | %d | %d | %d%n",
                    p.getPid(),
                    p.getArrivalTime(),
                    p.getFinishTime(),
                    p.getTurnaroundTime(),
                    p.getWaitingTime(),
                    p.getResponseTime());
        }
    }
}
