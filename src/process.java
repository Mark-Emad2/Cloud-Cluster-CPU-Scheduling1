public class process {
    private final int pid;
    private int arrivalTime;
    private int burstTime;
    private int priority;
    private int remainingTime;
    private int effectivePriority; //for ACS tier 3
    private processState state;
    private int tier;
    private int finishTime =-1;
    private int firstRunTime =-1;
    private int totalWaitingTime =0;


    public process(int pid, int arrivalTime, int burstTime, int priority, int remainingTime, int effectivePriority, processState state, int tier, int finishTime, int firstRunTime, int totalWaitingTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = remainingTime;
        this.effectivePriority = effectivePriority;
        this.state = state;
        this.tier = tier;
        this.finishTime = finishTime;
        this.firstRunTime = firstRunTime;
        this.totalWaitingTime = totalWaitingTime;
    }

    public int getPid() {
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

    public processState getState() {
        return state;
    }

    public int getTier() {
        return tier;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public int getFirstRunTime() {
        return firstRunTime;
    }

    public int getTotalWaitingTime() {
        return totalWaitingTime;
    }

    public void setArrivalTime(int arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public void setBurstTime(int burstTime) {
        this.burstTime = burstTime;
    }

    public void setPriority(int priority) {
        this.priority = priority;
        this.effectivePriority=priority;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public void setEffectivePriority(int effectivePriority) {
        this.effectivePriority = effectivePriority;
    }

    public void setState(processState state) {
        this.state = state;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public void setFirstRunTime(int t) {
        if (firstRunTime == -1) firstRunTime = t;
    }

    public void setTotalWaitingTime(int totalWaitingTime) {
        this.totalWaitingTime += totalWaitingTime;
    }
    public int getTurnaroundTime() { return finishTime - arrivalTime; }
    public int getResponseTime()   { return firstRunTime - arrivalTime; }

    public void decrementRemainingTime(int by){
        remainingTime -= by;
        if(remainingTime < 0) this.remainingTime = 0;
    }

    public boolean isFinished() {
        return remainingTime>0;
    }

    @Override
    public String toString() {
        return pid + "(rem:" + remainingTime + ", pri:" + effectivePriority + ", tier:" + tier + ")";
    }
}
