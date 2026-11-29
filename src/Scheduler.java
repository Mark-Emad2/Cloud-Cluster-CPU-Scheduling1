import java.util.List;


public interface Scheduler {
    Result run(List<Process> procs, int q, int csCost);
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
