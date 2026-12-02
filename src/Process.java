public class Process {
    private final String pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;
    private int remainingTime;
    private int effectivePriority;//for Acs tier 3
    private int finishTime = -1;
    private int firstRunTime = -1;
    public  int tier2EntryTime = -1;//when demoted how long for aging
    public int tier = 1;
    public int waitedInTier2 = 0;


    public Process(String pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
        this.effectivePriority = priority;
    }

    public String getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getEffectivePriority() {
        return effectivePriority;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public int getFirstRunTime() {
        return firstRunTime;
    }

    public void setRemainingTime(int r) {
        this.remainingTime = Math.max(0, r);
    }//no negative

    public void setEffectivePriority(int effectivePriority) {
        this.effectivePriority = effectivePriority;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public void setFirstRunTime(int t) {
        if (firstRunTime == -1) firstRunTime = t;
    }

    public int getTurnaroundTime() { return finishTime - arrivalTime; }
    public int getResponseTime()   { return firstRunTime - arrivalTime; }
    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }
    public void decrementRemainingTime(int by){
        remainingTime -= by;
        if(remainingTime < 0) this.remainingTime = 0;
    }

    public boolean isFinished() {
        return remainingTime<=0;
    }

    public String traceFormat() {
        return pid + " (remaining: " + remainingTime + ", Priority: " + effectivePriority + ")";
    }
    @Override
    public String toString() {
        return pid;
    }
}
