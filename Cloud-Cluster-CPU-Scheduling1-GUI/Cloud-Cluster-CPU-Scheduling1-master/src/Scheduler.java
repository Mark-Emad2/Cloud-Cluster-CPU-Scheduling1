import java.util.List;


public interface Scheduler {
    /**
     * Run the scheduling algorithm on the given processes.
     *
     * The scheduler MUTATES the Process objects (remaining, finishTime,
     * firstRunTime, effectivePriority). Callers must pass FRESH processes
     * each run — see Main.tc1() / tc2().
     *
     * Also prints a per-timestep trace to System.out (same format as PDF),
     * followed by the process table and averages.
     *
     * @param procs   processes to schedule (mutated in place)
     * @param q       time quantum (used by ACS; SJF ignores it)
     * @param csCost  context-switch cost charged on every switch
     * @return        Result containing per-process metrics + averages
     */
    Result run(List<Process> procs, int q, int csCost);

    /** Human-readable name for trace headers, CSV, and GUI. */
    String getName();
    class Result {
        public final List<Process> processes;
        public final double avgTurnaroundTime;
        public final double avgWaitingTime;
        public final double avgResponse;
        public final int totalCsTime;

        public Result(List<Process> processes, double avgTurnaroundTime, double avgWaitingTime, double avgResponse, int totalCsTime) {
            this.processes = processes;
            this.avgTurnaroundTime = avgTurnaroundTime;
            this.avgWaitingTime = avgWaitingTime;
            this.avgResponse = avgResponse;
            this.totalCsTime = totalCsTime;
        }
        public int finishTimeProcess(String pid){
            for(Process p:processes){
                if(p.getPid().equals(pid)){
                    return p.getFinishTime();
                }
            }
            throw new IllegalArgumentException("No such process: " + pid);
        }
    }
}
