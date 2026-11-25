import java.util.List;
import java.util.Locale;

/*
 * Regression gate - run it after EVERY change. Exit code 1 + FAIL lines if anything is wrong.
 *  A) ACS vs the PDF numbers (TC1, TC2)
 *  B) SJF vs hand-computed numbers (the PDF has none for SJF; derivation in the README)
 *  C) invariants on every (test case, CS, Q) of the sweep grid for all schedulers
 *  D) theory check: with CS = 0 preemptive SJF has the minimum possible average waiting time, so ACS can never beat it
 */
public class Validator {
    static int pass = 0, fail = 0;

    public static void main(String[] args) {
        System.out.println("--- A) ACS against the PDF ---");
        expect("TC1 ACS", new ACSScheduler(), TestCases.tc1(), new int[]{9, 13, 8}, "8.67", "4.33");
        expect("TC2 ACS", new ACSScheduler(), TestCases.tc2(), new int[]{18, 15, 20}, "16.00", "11.00");

        System.out.println("--- B) SJF against hand-computed values ---");
        expect("TC1 SJF", new SJFScheduler(), TestCases.tc1(), new int[]{4, 13, 6}, "6.33", "2.00");
        expect("TC2 SJF", new SJFScheduler(), TestCases.tc2(), new int[]{5, 17, 10}, "9.00", "4.00");

        System.out.println("--- C) invariants on the whole sweep grid ---");
        Scheduler[] scheds = {new SJFScheduler(), new ACSScheduler(), new RRBaseline()};
        int runs = 0, bad = 0;
        for (TestCase tc : TestCases.all()) {
            for (int cs : ExperimentSweep.CS_VALUES) {
                for (int q : ExperimentSweep.Q_VALUES) {
                    for (Scheduler s : scheds) {
                        runs++;
                        List<Process> ps = tc.fresh();
                        Scheduler.Result r = ExperimentSweep.runSilently(s, ps, q, cs);
                        String why = invariants(ps, r);
                        if (why != null) {
                            bad++;
                            check(false, s.getName() + " " + tc.name + " CS=" + cs + " Q=" + q + ": " + why);
                        }
                    }
                }
            }
        }
        if (bad == 0) check(true, "all " + runs + " runs satisfy the invariants");

        System.out.println("--- D) SJF is optimal for average waiting time when CS = 0 ---");
        boolean ok = true;
        for (TestCase tc : TestCases.all()) {
            for (int q : ExperimentSweep.Q_VALUES) {
                double sjf = ExperimentSweep.runSilently(new SJFScheduler(), tc.fresh(), q, 0).avgWaitingTime;
                double acs = ExperimentSweep.runSilently(new ACSScheduler(), tc.fresh(), q, 0).avgWaitingTime;
                if (sjf > acs + 1e-9) {
                    ok = false;
                    check(false, tc.name + " Q=" + q + ": SJF avgWT " + sjf + " > ACS avgWT " + acs);
                }
            }
        }
        if (ok) check(true, "SJF avgWT <= ACS avgWT for every test case at CS=0");

        System.out.println("\n==============================================");
        System.out.println(fail == 0 ? "VALIDATION PASSED  (" + pass + " checks)"
                : "VALIDATION FAILED  (" + fail + " failed, " + pass + " passed)");
        System.out.println("==============================================");
        if (fail > 0) System.exit(1);
    }

    private static String invariants(List<Process> ps, Scheduler.Result r) {
        int busy = 0;
        for (Process p : ps) {
            busy += p.getBurstTime();
            if (!p.isFinished()) return p.getPid() + " never finished";
            if (p.getFirstRunTime() < p.getArrivalTime()) return p.getPid() + " ran before it arrived";
            if (p.getFinishTime() < p.getArrivalTime() + p.getBurstTime()) return p.getPid() + " finished too early";
            if (p.getTurnaroundTime() != p.getWaitingTime() + p.getBurstTime()) return p.getPid() + " TAT != WT + burst";
            if (p.getWaitingTime() < 0 || p.getResponseTime() < 0) return p.getPid() + " negative metric";
            if (p.getResponseTime() > p.getWaitingTime()) return p.getPid() + " response > waiting";
        }
        if (Metrics.makespan(ps) < busy + r.totalCsTime) return "schedule shorter than work + context switches";
        return null;
    }

    private static void expect(String name, Scheduler s, TestCase tc, int[] finish, String avgTat, String avgWt) {
        List<Process> ps = tc.fresh();
        Scheduler.Result r = ExperimentSweep.runSilently(s, ps, tc.quantum, tc.cs);
        for (int i = 0; i < finish.length; i++) {
            check(r.finishTimeProcess("P" + (i + 1)) == finish[i],
                    name + " P" + (i + 1) + " finish = " + finish[i] + " (got " + r.finishTimeProcess("P" + (i + 1)) + ")");
        }
        check(String.format(Locale.US, "%.2f", r.avgTurnaroundTime).equals(avgTat),
                name + " avg TAT = " + avgTat + " (got " + String.format(Locale.US, "%.2f", r.avgTurnaroundTime) + ")");
        check(String.format(Locale.US, "%.2f", r.avgWaitingTime).equals(avgWt),
                name + " avg WT = " + avgWt + " (got " + String.format(Locale.US, "%.2f", r.avgWaitingTime) + ")");
    }

    private static void check(boolean ok, String msg) {
        if (ok) pass++;
        else fail++;
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + msg);
    }
}
