# Cloud-Cluster CPU Scheduling Simulator (CS241 - Assignment 2)

## Build and run
    javac -d out src/*.java
    java -cp out Main          menu: PDF test cases / our test cases / custom input / sweep / validator
    java -cp out Validator     regression gate (must end with VALIDATION PASSED)
Menu option 4 (or `java -cp out ExperimentSweep`) runs the CS x Q experiments and writes the CSV files to results/
(the folder is created automatically). The figures in the report were drawn from those numbers.

## Files
| File | Role |
|---|---|
| Process, Scheduler, processState | model + interface (`run(procs, q, cs)` returns `Scheduler.Result`) |
| SJFScheduler | preemptive SJF (shortest remaining time), context switch charged on every change of process |
| ACSScheduler, TierQueue, TracePrinter | Tier 1 RR -> Tier 2 non-preemptive priority -> Tier 3 aging; trace printed like the PDF |
| Metrics | PDF-format table/averages, CPU utilization |
| TestCase, TestCases | TC1, TC2 from the PDF; TC3-TC6 our own fixed test cases |
| Main | menu + validated custom input |
| ExperimentSweep | Requirement 3 data: CS in 0..3 x Q in 2..5, writes results/*.csv |
| RRBaseline | plain Round Robin = "ACS without Tier 2", used only in the report's trade-off discussion |
| Validator / ACSCheck | checks against the PDF numbers, hand-computed SJF numbers and invariants |

## Conventions
* Smaller priority number = more important. Aging: effective = priority - floor(waited in Tier 2 / 4), evaluated at every Tier 2 decision. The assignment leaves the aging interval open (the TA confirmed it is our choice), so it is fixed at 4 time units, the value of the assignment's examples (constant `AGING_STEP` in TierQueue.java).
* A context switch (CS time units, nothing runs) is charged whenever the CPU goes to a different process than the previous one, also after a process finishes, never before the first dispatch.
* Tier 2 decision is taken at the start of the context switch (like the PDF: aging at T=11, switch 11-12).
* Waiting = turnaround - burst (context switch time counts as waiting). Response = first CPU time - arrival; it has its own column in every output table and an average line.
* CPU utilization = sum of bursts / finish time of the last process.

## SJF hand check (the PDF has no SJF numbers)
TC1 (CS=0): P1 0-4, P3 4-6, P2 6-13 -> finish 4/13/6, avg TAT 6.33, avg WT 2.00.
TC2 (CS=1): P1 0-5, CS 5-6, P3 6-10, CS 10-11, P2 11-17 -> finish 5/17/10, avg TAT 9.00, avg WT 4.00.
