import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

/*
 * Requirement 3, first bullet: for EACH test case apply different CS and Q values.
 * Grid: CS in {0,1,2,3} x Q in {2,3,4,5}  (16 runs per scheduler per test case).
 * Output (folder results/):
 *   sweep_SJF.csv , sweep_ACS.csv   columns: case,CS,Q,avgWT,avgTAT,avgRT      -> used by plot_graphs.py
 *   sweep_all.csv                    + scheduler, cpuUtil, csTime, makespan, also the RR baseline -> Tier-2 discussion
 * SJF does not use Q, so its rows are identical for every Q (its "Q" lines in the graphs are flat - that is correct).
 */
public class ExperimentSweep {
    static final int[] CS_VALUES = {0, 1, 2, 3};
    static final int[] Q_VALUES = {2, 3, 4, 5};

    public static void main(String[] args) throws Exception {
        run("results");
    }

    public static void run(String dirName) throws Exception {
        File dir = new File(dirName);
        dir.mkdirs();
        Scheduler[] scheds = {new SJFScheduler(), new ACSScheduler(), new RRBaseline()};
        String[] names = {"SJF", "ACS", "RR"};
        List<TestCase> cases = TestCases.all();

        try (PrintWriter all = new PrintWriter(new File(dir, "sweep_all.csv"), "UTF-8")) {
            all.print("scheduler,case,CS,Q,avgWT,avgTAT,avgRT,cpuUtil,csTime,makespan\n");
            for (int k = 0; k < scheds.length; k++) {
                PrintWriter own = null;
                if (k < 2) {
                    own = new PrintWriter(new File(dir, "sweep_" + names[k] + ".csv"), "UTF-8");
                    own.print("case,CS,Q,avgWT,avgTAT,avgRT\n");
                }
                for (TestCase tc : cases) {
                    for (int cs : CS_VALUES) {
                        for (int q : Q_VALUES) {
                            List<Process> ps = tc.fresh();
                            Scheduler.Result r = runSilently(scheds[k], ps, q, cs);
                            String core = String.format(Locale.US, "%s,%d,%d,%.2f,%.2f,%.2f",
                                    tc.name, cs, q, r.avgWaitingTime, r.avgTurnaroundTime, r.avgResponse);
                            if (own != null) own.print(core + "\n");
                            all.print(names[k] + "," + core + String.format(Locale.US, ",%.4f,%d,%d%n",
                                    Metrics.utilization(ps), r.totalCsTime, Metrics.makespan(ps)));
                        }
                    }
                }
                if (own != null) own.close();
            }
        }
        System.out.println("Wrote " + dirName + "/sweep_SJF.csv, sweep_ACS.csv and sweep_all.csv ("
                + cases.size() + " test cases x " + CS_VALUES.length + " CS x " + Q_VALUES.length + " Q).");
    }

    /** The schedulers print their trace to System.out; during a sweep that would be thousands of lines. */
    static Scheduler.Result runSilently(Scheduler s, List<Process> ps, int q, int cs) {
        PrintStream old = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            return s.run(ps, q, cs);
        } finally {
            System.setOut(old);
        }
    }
}
