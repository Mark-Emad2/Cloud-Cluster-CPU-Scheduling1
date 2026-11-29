import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Timeline {


    public static class snapshot{
        public final int  time;
        public final String runiingPid;
        public final List<String>tier1;
        public final List<String>tier2;
        public final String note;//cs


        public snapshot(int time, String runiingPid, List<String> tier1, List<String> tier2, String note) {
            this.time = time;
            this.runiingPid = runiingPid;
            this.tier1 = tier1;
            this.tier2 = tier2;
            this.note = note;
        }
    }

    private final List<snapshot> snapshots;
    public Timeline(List<snapshot> snapshots) {
        this.snapshots = snapshots;
    }

    public List<snapshot> getSnapshots() {
        return snapshots;
    }
    public Map<String, Integer> getFinishTimes() { /* impl later */ return null; }
}