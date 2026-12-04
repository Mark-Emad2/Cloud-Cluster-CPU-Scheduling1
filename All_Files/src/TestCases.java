import java.util.ArrayList;
import java.util.List;

/*
 * TC1 and TC2 are copied from the assignment PDF (they are the ground truth).
 * TC3-TC6 are OUR OWN fixed test cases for the report (Requirement 3 says "using your generated test cases").
 * They are fixed on purpose: the report's graphs and tables must be reproducible by the TA.
 */
public class TestCases {

    public static TestCase tc1() {
        return new TestCase("TC1", "PDF test case 1", 3, 0,
                new int[][]{{0, 4, 2}, {1, 7, 3}, {3, 2, 1}});
    }

    public static TestCase tc2() {
        return new TestCase("TC2", "PDF test case 2", 3, 1,
                new int[][]{{0, 5, 4}, {1, 6, 2}, {4, 4, 3}});
    }

    /** One long low-priority batch job + short interactive jobs arriving while it runs. */
    public static TestCase tc3() {
        return new TestCase("TC3", "Mixed workload: batch + interactive", 3, 1,
                new int[][]{{0, 9, 5}, {1, 3, 2}, {2, 8, 4}, {3, 2, 1}, {5, 6, 3}, {12, 4, 1}});
    }

    /** Many long jobs keep Tier 2 busy: a low-priority job waits a long time, so aging decides the order. */
    public static TestCase tc4() {
        return new TestCase("TC4", "Batch-heavy: Tier 2 congestion / aging", 2, 1,
                new int[][]{{0, 10, 4}, {1, 9, 2}, {2, 8, 1}, {3, 7, 2}, {8, 6, 1}, {14, 5, 1}});
    }

    /** Everything arrives together: pure Round Robin behaviour in Tier 1, then Tier 2 ordering by priority. */
    public static TestCase tc5() {
        return new TestCase("TC5", "All processes arrive at t=0", 3, 1,
                new int[][]{{0, 6, 3}, {0, 2, 2}, {0, 8, 1}, {0, 3, 4}, {0, 5, 2}});
    }

    /** Shows the COST of Tier 2: a long demoted job runs non-preemptively, so jobs arriving later must wait for it. */
    public static TestCase tc6() {
        return new TestCase("TC6", "Batch job blocks late interactive jobs (Tier 2 cost)", 3, 1,
                new int[][]{{0, 12, 3}, {5, 2, 1}, {7, 2, 1}});
    }

    public static List<TestCase> pdfCases() {
        return List.of(tc1(), tc2());
    }

    public static List<TestCase> ownCases() {
        return List.of(tc3(), tc4(), tc5(), tc6());
    }

    public static List<TestCase> all() {
        List<TestCase> l = new ArrayList<>(pdfCases());
        l.addAll(ownCases());
        return l;
    }
}
