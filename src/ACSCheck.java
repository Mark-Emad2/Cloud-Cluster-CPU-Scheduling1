import java.util.ArrayList;
import java.util.List;

public class ACSCheck {

    public static void main(String[] args) {
        boolean ok = true;
        ok &= check("Test Case 1", tc1(), 3, 0, new int[]{9, 13, 8}, 8.67, 4.33);
        ok &= check("Test Case 2", tc2(), 3, 1, new int[]{18, 15, 20}, 16.00, 11.00);
        System.out.println(ok ? "ALL CHECKS PASSED" : "CHECKS FAILED");
        if (!ok) System.exit(1);
    }

    static List<Process> tc1() {
        List<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 4, 2));
        list.add(new Process("P2", 1, 7, 3));
        list.add(new Process("P3", 3, 2, 1));
        return list;
    }

    static List<Process> tc2() {
        List<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 5, 4));
        list.add(new Process("P2", 1, 6, 2));
        list.add(new Process("P3", 4, 4, 3));
        return list;
    }

    private static boolean check(String name, List<Process> procs, int q, int cs,
                                 int[] finish, double avgTat, double avgWt) {
        Scheduler.Result r = new ACSScheduler().run(procs, q, cs);
        boolean ok = Math.abs(r.avgTurnaroundTime - avgTat) < 0.005
                && Math.abs(r.avgWaitingTime - avgWt) < 0.005;
        for (int i = 0; i < finish.length; i++) {
            ok &= r.finishTimeProcess("P" + (i + 1)) == finish[i];
        }
        System.out.println(name + ": " + (ok ? "PASS" : "FAIL"));
        System.out.println();
        return ok;
    }
}
