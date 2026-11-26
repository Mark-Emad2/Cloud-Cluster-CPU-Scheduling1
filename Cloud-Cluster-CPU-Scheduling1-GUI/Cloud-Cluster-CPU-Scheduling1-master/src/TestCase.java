import java.util.ArrayList;
import java.util.List;

/* A named test case: the process data plus its own Q and CS. fresh() gives NEW Process objects every call,
   because the schedulers mutate them (see Scheduler.java) - never reuse a list between two runs. */
public class TestCase {
    public final String name, description;
    public final int quantum, cs;
    private final int[][] data;          // {arrival, burst, priority} for P1, P2, ...

    public TestCase(String name, String description, int quantum, int cs, int[][] data) {
        this.name = name;
        this.description = description;
        this.quantum = quantum;
        this.cs = cs;
        this.data = data;
    }

    public List<Process> fresh() {
        List<Process> out = new ArrayList<>();
        for (int i = 0; i < data.length; i++) out.add(new Process("P" + (i + 1), data[i][0], data[i][1], data[i][2]));
        return out;
    }
}
