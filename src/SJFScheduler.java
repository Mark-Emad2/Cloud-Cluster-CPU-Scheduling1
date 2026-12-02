import java.util.List;


public class SJFScheduler implements Scheduler{
    @Override
    public String getName() { return "Preemptive SJF"; }

    private Process pickShortestRemaining(List<Process> pro, int time){
        Process shortest = null;
        for(Process p:pro){
            if(p.getArrivalTime()<=time && !p.isFinished()){
                if(shortest==null || p.getRemainingTime()<shortest.getRemainingTime()
                || (p.getRemainingTime()==shortest.getRemainingTime() && p.getArrivalTime()<shortest.getArrivalTime())
                ||(p.getRemainingTime()==shortest.getRemainingTime() && p.getArrivalTime()==shortest.getArrivalTime()
                        && p.getPid().compareTo(shortest.getPid()) < 0)){
                    shortest=p;
                }
            }
        }
        return shortest;
    }
    @Override
    public Result run(List<Process>processes ,int q, int csCost){
        int time=0;
        int totalCs=0;
        Process prev=null;
        System.out.println("\n=== " + getName() + "  (Q=" + q + " ignored, CS=" + csCost + ") ===");
        System.out.println("Time | Process | Remaining");

        while(anyUnfinshed(processes)){
            Process pick = pickShortestRemaining(processes, time);
            if(pick==null){
                System.out.println(time+"idle-");
                time++;
                continue;
            }
            //simulate cs
            if(csCost>0 && prev!=null &&pick!=prev){
                for (int i = 0; i < csCost; i++) {
                    System.out.println(time + " | CS (" + prev.getPid() + " -> " + pick.getPid() + ") | -");
                    time++;
                    totalCs++;
                }
            }
            pick.setFirstRunTime(time);//record first run; compute response
            pick.decrementRemainingTime(1);
            if(pick.isFinished()){
                pick.setRemainingTime(0);
                // time starts from 0 so +1
                pick.setFinishTime(time + 1);
            }
            System.out.println(time + " | " + pick.getPid() + " | " + pick.getRemainingTime());
            prev = pick;
            time++;
        }
        double aveWaitingTime = 0, aveTurnaroundTime = 0, aveResponse = 0;
        for (Process p : processes) {
            aveWaitingTime+=p.getWaitingTime();
            aveTurnaroundTime+=p.getTurnaroundTime();
            aveResponse+=p.getResponseTime();
        }
        int n = processes.size();
        aveWaitingTime/=n;
        aveTurnaroundTime/=n;
        aveResponse/=n;
        printTable(processes);
        printAverages(processes);
        return new Result(processes, aveTurnaroundTime, aveWaitingTime, aveResponse, totalCs);


    }
    private boolean anyUnfinshed(List<Process> processes){
        for(Process p:processes){
            if(!p.isFinished()){
                return true;
            }
        }
        return false;
    }
    private void printTable(List<Process> procs) {
        System.out.println("\nProcess | Arrival Time | Finish Time | Turnaround Time | Waiting Time | Response Time");
        for (Process p : procs) {
            System.out.printf("%s | %d | %d | %d | %d | %d%n",
                    p.getPid(),
                    p.getArrivalTime(),
                    p.getFinishTime(),
                    p.getTurnaroundTime(),
                    p.getWaitingTime(),
                    p.getResponseTime());
        }
    }

    private void printAverages(List<Process> pro) {
        int n=pro.size();
        double turnAroundTime = 0, waitingTime = 0;
        String turnParts="",waitingParts="";
        for(int i=0;i<n;i++){
            Process p = pro.get(i);
            turnAroundTime+=p.getTurnaroundTime();
            waitingTime+=p.getWaitingTime();
            if(i>0){
                turnParts+="+";
                waitingParts+="+";
            }
            turnParts+=p.getTurnaroundTime();
            waitingParts+=p.getWaitingTime();
        }
        //%n new line %s string %d decimal %f float
        System.out.printf("%nAverage Turnaround Time: (%s)/%d = %.2f time units%n", turnParts, n, turnAroundTime / n);
        System.out.printf("Average Waiting Time: (%s)/%d = %.2f time units%n", waitingParts, n, waitingTime / n);
    }
}
