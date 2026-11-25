import java.util.List;
import java.util.Locale;

/*
 * Shared output + metric helpers, so SJF and ACS print the tables EXACTLY like the assignment PDF:
 *   Process | Arrival Time | Finish Time | Turnaround Time | Waiting Time | Response Time
 *   Average Turnaround Time: (9 + 12 + 5)/3 = 8.67 time units
 * Locale.US is forced: on an Arabic-locale PC printf would otherwise print "8,67" (comma) and break the CSVs.
 */
public class Metrics {

    public static void printTable(List<Process> procs) {
        System.out.println("\nProcess | Arrival Time | Finish Time | Turnaround Time | Waiting Time | Response Time");
        for (Process p : procs) {
            System.out.printf(Locale.US, "%s | %d | %d | %d | %d | %d%n",
                    p.getPid(), p.getArrivalTime(), p.getFinishTime(),
                    p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime());
        }
    }

    public static void printAverages(List<Process> procs) {
        int n = procs.size();
        StringBuilder tat = new StringBuilder(), wt = new StringBuilder(), rt = new StringBuilder();
        for (int i = 0; i < n; i++) {
            Process p = procs.get(i);
            String sep = i > 0 ? " + " : "";
            tat.append(sep).append(p.getTurnaroundTime());
            wt.append(sep).append(p.getWaitingTime());
            rt.append(sep).append(p.getResponseTime());
        }
        System.out.printf(Locale.US, "%nAverage Turnaround Time: (%s)/%d = %.2f time units%n", tat, n, avgTat(procs));
        System.out.printf(Locale.US, "Average Waiting Time: (%s)/%d = %.2f time units%n", wt, n, avgWt(procs));
        System.out.printf(Locale.US, "Average Response Time: (%s)/%d = %.2f time units%n", rt, n, avgRt(procs));
    }

    public static double avgTat(List<Process> ps) {
        double s = 0;
        for (Process p : ps) s += p.getTurnaroundTime();
        return ps.isEmpty() ? 0 : s / ps.size();
    }

    public static double avgWt(List<Process> ps) {
        double s = 0;
        for (Process p : ps) s += p.getWaitingTime();
        return ps.isEmpty() ? 0 : s / ps.size();
    }

    public static double avgRt(List<Process> ps) {
        double s = 0;
        for (Process p : ps) s += p.getResponseTime();
        return ps.isEmpty() ? 0 : s / ps.size();
    }

    /** Last finish time = total length of the schedule. */
    public static int makespan(List<Process> ps) {
        int m = 0;
        for (Process p : ps) m = Math.max(m, p.getFinishTime());
        return m;
    }

    /** CPU utilization = useful work (sum of bursts) / total time. Context switches and idle time are not useful. */
    public static double utilization(List<Process> ps) {
        int busy = 0;
        for (Process p : ps) busy += p.getBurstTime();
        int total = makespan(ps);
        return total == 0 ? 0 : (double) busy / total;
    }
}
