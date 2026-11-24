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
                    runACS(sampleTc1(), "Test Case 1");
                    break;
                case 4:
                    runACS(sampleTc2(), "Test Case 2");
                    break;
                case 5:
                    rerunLast();
                    break;
                case 6:
                    listBuiltIn();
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

    private static List<Process> sampleTc1(){
        List<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 4, 2));
        list.add(new Process("P2", 1, 7, 3));
        list.add(new Process("P3", 3, 2, 1));
        return list;
    }
    private static List<Process> sampleTc2(){
        List<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 5, 4));
        list.add(new Process("P2", 1, 6, 2));
        list.add(new Process("P3", 4, 4, 3));
        return list;
    }
    private static void listBuiltIn() {
        System.out.println("\nBuilt-in test cases:");
        System.out.println("  TC1: P1(0,4,2)  P2(1,7,3)  P3(3,2,1)");
        System.out.println("  TC2: P1(0,5,4)  P2(1,6,2)  P3(4,4,3)");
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
        lastProcesses = processes;
        lastLabel = name + " [ACS, quantom=" + quantum + ", context switch=" + contextSwitch + "]";
    }
    private static void runSJF(List<Process> processes, String name) {
        System.out.print("context switch: ");
        int contextSwitch = Integer.parseInt(IN.nextLine().trim());
        System.out.println("\n>>> Running SJF on " + name + " (context switch=" + contextSwitch + ")");
        Scheduler.Result r = new SJFScheduler().run(cloneAll(processes), 1, contextSwitch);
        summarize("SJF", r, 0, contextSwitch);
        lastProcesses = processes;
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

    private static void printBanner() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   Cloud-Cluster CPU Scheduling Simulator (CS241)     ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║  1) Enter processes + run ACS                        ║");
        System.out.println("║  2) Enter processes + run Preemptive SJF             ║");
        System.out.println("║  3) Run built-in Test Case 1 (ACS)                   ║");
        System.out.println("║  4) Run built-in Test Case 2 (ACS)                   ║");
        System.out.println("║  5) Re-run last dataset with new Q/CS                ║");
        System.out.println("║  6) Show built-in test cases                         ║");
        System.out.println("║  0) Exit                                             ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
