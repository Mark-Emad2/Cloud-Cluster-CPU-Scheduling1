import java.util.ArrayList;
import java.util.List;


public class TestCases {

    public static TestCase tc1() {
        return new TestCase("TC1", "PDF test case 1", 3, 0,
                new int[][]{{0, 4, 2}, {1, 7, 3}, {3, 2, 1}});
    }

    public static TestCase tc2() {
        return new TestCase("TC2", "PDF test case 2", 3, 1,
                new int[][]{{0, 5, 4}, {1, 6, 2}, {4, 4, 3}});
    }

    public static TestCase tc3() {
        return new TestCase("TC3", "Mixed workload: batch + interactive", 3, 1,
                new int[][]{{0, 9, 5}, {1, 3, 2}, {2, 8, 4}, {3, 2, 1}, {5, 6, 3}, {12, 4, 1}});
    }

    public static TestCase tc4() {
        return new TestCase("TC4", "Batch-heavy: Tier 2 congestion / aging", 2, 1,
                new int[][]{{0, 10, 4}, {1, 9, 2}, {2, 8, 1}, {3, 7, 2}, {8, 6, 1}, {14, 5, 1}});
    }

    public static TestCase tc5() {
        return new TestCase("TC5", "All processes arrive at t=0", 3, 1,
                new int[][]{{0, 6, 3}, {0, 2, 2}, {0, 8, 1}, {0, 3, 4}, {0, 5, 2}});
    }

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
