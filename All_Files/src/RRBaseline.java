import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/*
 * NOT one of the required schedulers. Plain Round Robin = "ACS without the Tier 2 demotion".
 * It is used ONLY in the report analysis (Requirement 3, second question) so the Tier-2 trade-off can be
 * shown with numbers: same Q, same CS, but nobody is demoted, everybody keeps being preempted every Q.
 * Silent: it prints nothing.
 */
public class RRBaseline implements Scheduler {
    @Override
    public String getName() { return "Round Robin (baseline, no Tier 2)"; }

    @Override
    public Result run(List<Process> procs, int q, int cs) {
        List<Process> byArrival = new ArrayList<>(procs);
        byArrival.sort(Comparator.comparingInt(Process::getArrivalTime));
        Deque<Process> queue = new ArrayDeque<>();
        Process last = null;
        int time = 0, next = 0, finished = 0, totalCs = 0;

        while (finished < byArrival.size()) {
            while (next < byArrival.size() && byArrival.get(next).getArrivalTime() <= time) queue.addLast(byArrival.get(next++));
            if (queue.isEmpty()) {                                 // idle until the next arrival
                time = byArrival.get(next).getArrivalTime();
                continue;
            }
            Process p = queue.pollFirst();
            if (last != null && last != p && cs > 0) {
                time += cs;
                totalCs += cs;
            }
            p.setFirstRunTime(time);
            int run = Math.min(q, p.getRemainingTime());
            time += run;
            p.decrementRemainingTime(run);
            last = p;
            while (next < byArrival.size() && byArrival.get(next).getArrivalTime() <= time) queue.addLast(byArrival.get(next++));
            if (p.isFinished()) {
                p.setFinishTime(time);
                finished++;
            } else {
                queue.addLast(p);
            }
        }
        return new Result(procs, Metrics.avgTat(procs), Metrics.avgWt(procs), Metrics.avgRt(procs), totalCs);
    }
}
