import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * Entry point. Menu (also works with an argument for scripts: pdf | own | custom | sweep | validate):
 *   1) Run the PDF test cases (TC1, TC2)           -> trace + table + averages for SJF and ACS
 *   2) Run our own test cases (TC3-TC6)
 *   3) Custom input: the user types processes, Q and CS
 *   4) Experiment sweep -> results/*.csv (input for plot_graphs.py / the report)
 *   5) Validator
 */
public class Main {
    static final int MAX_PROCESSES = 20, MAX_TIME = 1000, MAX_PRIORITY = 100, MAX_Q = 100, MAX_CS = 100;
    static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            dispatch(args[0]);
            return;
        }
        while (true) {
            System.out.println("\n=========== Cloud-Cluster CPU Scheduling Simulator ===========");
            System.out.println("1) Run the PDF test cases (TC1, TC2)");
            System.out.println("2) Run our own test cases (TC3-TC6)");
            System.out.println("3) Enter my own processes");
            System.out.println("4) Run the CS x Q experiment sweep (writes results/*.csv)");
            System.out.println("5) Run the validator");
            System.out.println("0) Exit");
            int c = readInt("Choice", 0, 5);
            if (c == 0) return;
            dispatch(String.valueOf(c));
        }
    }

    static void dispatch(String c) throws Exception {
        switch (c) {
            case "1": case "pdf": runCases(TestCases.pdfCases()); break;
            case "2": case "own": runCases(TestCases.ownCases()); break;
            case "3": case "custom": runCustom(); break;
            case "4": case "sweep": ExperimentSweep.run("results"); break;
            case "5": case "validate": Validator.main(new String[0]); break;
            default: System.out.println("Unknown option: " + c);
        }
    }

    static void runCases(List<TestCase> cases) {
        for (TestCase tc : cases) {
            System.out.println("\n################ " + tc.name + " - " + tc.description + " ################");
            printInput(tc.fresh());
            System.out.println("Q = " + tc.quantum + "\nCS = " + tc.cs);
            new SJFScheduler().run(tc.fresh(), tc.quantum, tc.cs);
            new ACSScheduler().run(tc.fresh(), tc.quantum, tc.cs);
        }
    }

    static void runCustom() {
        int n = readInt("Number of processes", 1, MAX_PROCESSES);
        List<Process> base = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            System.out.println("Process P" + i + ":");
            int a = readInt("  arrival time", 0, MAX_TIME);
            int b = readInt("  burst time", 1, MAX_TIME);
            int p = readInt("  priority (smaller = more important)", 0, MAX_PRIORITY);
            base.add(new Process("P" + i, a, b, p));
        }
        int q = readInt("Time quantum Q", 1, MAX_Q);
        int cs = readInt("Context switch cost CS", 0, MAX_CS);
        int which = readInt("Scheduler: 1) SJF  2) ACS  3) both", 1, 3);
        // the schedulers modify the Process objects, so every run gets its own fresh copies
        if (which != 2) new SJFScheduler().run(copy(base), q, cs);
        if (which != 1) new ACSScheduler().run(copy(base), q, cs);
    }

    static List<Process> copy(List<Process> src) {
        List<Process> out = new ArrayList<>();
        for (Process p : src) out.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()));
        return out;
    }

    static void printInput(List<Process> ps) {
        System.out.println("Process | Arrival Time | Burst Time | Initial Priority");
        for (Process p : ps)
            System.out.println(p.getPid() + " | " + p.getArrivalTime() + " | " + p.getBurstTime() + " | " + p.getPriority());
    }

    /** Reads an integer in [min, max]; anything else (text, 2000 instead of 20, ...) is rejected and asked again. */
    static int readInt(String label, int min, int max) {
        while (true) {
            System.out.print(label + " [" + min + "-" + max + "]: ");
            if (!in.hasNextLine()) throw new IllegalStateException("input closed");
            String line = in.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v >= min && v <= max) return v;
                System.out.println("  must be in [" + min + ", " + max + "]");
            } catch (NumberFormatException e) {
                System.out.println("  please type a whole number");
            }
        }
    }
}
