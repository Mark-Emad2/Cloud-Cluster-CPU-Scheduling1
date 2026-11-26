import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static List<Process> lastProcesses = null;
    private static String lastLabel = null;
    public static void main(String[] args) {
        boolean  running = true;
        while (running) {
            printBanner();
            System.out.print("Choose an option: ");
            int choice = Integer.parseInt(IN.nextLine().trim());
            switch (choice) {
                case 1:
                    runACS(enterProcesses(), "Manual input");
                    break;
                case 2:
                    runSJF(enterProcesses(), "Manual input");
                    break;
                case 3:
                    runACS(TestCases.tc1());
                    break;
                case 4:
                    runACS(TestCases.tc2());
                    break;
                case 5:
                    rerunLast();
                    break;
                case 6:
                    runOwnCases();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Wrong choice. Try again.");

            }
        }
        System.out.println("Bye.");
    }

    private static List<Process> cloneAll(List<Process> src) {
        List<Process> copy = new ArrayList<>(src.size());
        for (Process p : src)
            copy.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()));
        return copy;
    }
    private static List<Process> enterProcesses(){
        System.out.print("How many processes? enter a number between 1 and 6 ");
        int numP = Integer.parseInt(IN.nextLine().trim());
        List<Process>list = new ArrayList<>();
        for (int i = 1; i <= numP; i++) {
            System.out.println("-- Process " + i + " --");
            System.out.print("  PID: ");
            String pid=IN.nextLine().trim();
            System.out.print("  Arrival time: ");
            int arrival=Integer.parseInt(IN.nextLine().trim());
            System.out.print("  Burst time: ");
            int burst=Integer.parseInt(IN.nextLine().trim());
            System.out.print("  Priority: ");
            int priority=Integer.parseInt(IN.nextLine().trim());
            list.add(new Process(pid, arrival, burst, priority));
        }
        return list;
    }

    private static void summarize(String name, Scheduler.Result r, int Quantum, int contextSwitch) {
        System.out.printf("%n── %s summary (Q=%d, CS=%d) ──%n", name, Quantum, contextSwitch);
        System.out.printf("  Avg Turnaround : %.2f%n", r.avgTurnaroundTime);
        System.out.printf("  Avg Waiting    : %.2f%n", r.avgWaitingTime);
        System.out.printf("  Avg Response   : %.2f%n", r.avgResponse);
        System.out.printf("  Total CS time  : %d%n", r.totalCsTime);
    }
    private static void runACS(List<Process> processes, String name) {
        System.out.print("Quantum: ");
        int quantum = Integer.parseInt(IN.nextLine().trim());
        System.out.print("context switch: ");
        int contextSwitch = Integer.parseInt(IN.nextLine().trim());
        System.out.println("\n>>> Running ACS on " +name+ " (quantom=" + quantum + ", context switch=" + contextSwitch + ")");
        Scheduler.Result r = new ACSScheduler().run(cloneAll(processes), quantum, contextSwitch);
        summarize("ACS", r, quantum, contextSwitch);
        lastProcesses = cloneAll(processes);
        lastLabel = name + " [ACS, quantom=" + quantum + ", context switch=" + contextSwitch + "]";
    }
    private static void runSJF(List<Process> processes, String name) {
        System.out.print("context switch: ");
        int contextSwitch = Integer.parseInt(IN.nextLine().trim());
        System.out.println("\n>>> Running SJF on " + name + " (context switch=" + contextSwitch + ")");
        Scheduler.Result r = new SJFScheduler().run(cloneAll(processes), 1, contextSwitch);
        summarize("SJF", r, 0, contextSwitch);
        lastProcesses = cloneAll(processes);
        lastLabel = name + " [SJF, context switch=" + contextSwitch + "]";
    }
    private static void rerunLast() {
        if (lastProcesses == null) {
            System.out.println("Nothing to re-run yet.");
            return;
        }
        System.out.println("\n>>> Re-running last dataset: " + lastLabel);
        System.out.print("Quantum: ");
        int quantum = Integer.parseInt(IN.nextLine().trim());
        System.out.print("Context switch: ");
        int contextSwitch = Integer.parseInt(IN.nextLine().trim());
        System.out.print("Scheduler [1=ACS, 2=SJF]: ");
        int s = Integer.parseInt(IN.nextLine().trim());
        List<Process> fresh = cloneAll(lastProcesses);
        Scheduler.Result r = (s == 1)
                ? new ACSScheduler().run(fresh, quantum, contextSwitch)
                : new SJFScheduler().run(fresh, 1, contextSwitch);
        summarize(s == 1 ? "ACS" : "SJF", r, quantum, contextSwitch);
        lastProcesses = cloneAll(lastProcesses);
        lastLabel = (s == 1 ? "ACS" : "SJF")
                + " [Q=" + quantum + ", CS=" + contextSwitch + "]";

    }

    private static void runOwnCases() {
        System.out.print("Which own test case? (3-6) or 0 for all: ");
        int pick = Integer.parseInt(IN.nextLine().trim());

        List<TestCase> toRun = new ArrayList<>();
        if (pick == 0)      toRun = TestCases.ownCases();
        else if (pick == 3) toRun.add(TestCases.tc3());
        else if (pick == 4) toRun.add(TestCases.tc4());
        else if (pick == 5) toRun.add(TestCases.tc5());
        else if (pick == 6) toRun.add(TestCases.tc6());
        else { System.out.println("Invalid."); return; }

        System.out.print("Scheduler [1=ACS, 2=SJF, 3=both]: ");
        int which = Integer.parseInt(IN.nextLine().trim());

        for (TestCase tc : toRun) {
            if (which == 1 || which == 3) runACS(tc);
            if (which == 2 || which == 3) runSJF(tc);
        }
    }

    private static void runACS(TestCase tc) {
        System.out.print("Quantum [" + tc.quantum + "]: ");
        String qLine = IN.nextLine().trim();
        int q = qLine.isEmpty() ? tc.quantum : Integer.parseInt(qLine);

        System.out.print("Context switch [" + tc.cs + "]: ");
        String csLine = IN.nextLine().trim();
        int cs = csLine.isEmpty() ? tc.cs : Integer.parseInt(csLine);

        System.out.println("\n>>> Running ACS on " + tc.name
                + " (Q=" + q + ", CS=" + cs + ")");
        Scheduler.Result r = new ACSScheduler().run(tc.fresh(), q, cs);
        summarize("ACS", r, q, cs);

        lastProcesses = tc.fresh();
        lastLabel = tc.name + " [ACS, Q=" + q + ", CS=" + cs + "]";
    }

    private static void runSJF(TestCase tc) {
        System.out.print("Context switch [" + tc.cs + "]: ");
        String csLine = IN.nextLine().trim();
        int cs = csLine.isEmpty() ? tc.cs : Integer.parseInt(csLine);

        System.out.println("\n>>> Running SJF on " + tc.name
                + " (Q ignored, CS=" + cs + ")");
        Scheduler.Result r = new SJFScheduler().run(tc.fresh(), 1, cs);
        summarize("SJF", r, 0, cs);

        lastProcesses = tc.fresh();
        lastLabel = tc.name + " [SJF, CS=" + cs + "]";
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   CPU El ghalabah (CS241)                            ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║  1) Enter processes + run ACS                        ║");
        System.out.println("║  2) Enter processes + run Preemptive SJF             ║");
        System.out.println("║  3) Run built-in Test Case 1 (ACS)                   ║");
        System.out.println("║  4) Run built-in Test Case 2 (ACS)                   ║");
        System.out.println("║  5) Re-run last dataset with new Q/CS                ║");
        System.out.println("║  6) Run own test cases (TC3–TC6)                     ║");
        System.out.println("║  0) Exit                                             ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
