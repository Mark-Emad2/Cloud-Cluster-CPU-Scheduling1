# GUI (Bonus) - what was added / changed

## Summary
- **Added 1 new file:** `src/GUI.java`
- **Modified existing files:** **none** (Main, ACSScheduler, SJFScheduler, TierQueue, Process, TestCases, ... are untouched)
- The old console menu (`Main.java`) still works exactly as before.

## How to run
Run the `main()` of `src/GUI.java` (IntelliJ: right-click `GUI.java` > Run 'GUI.main()'),
or from the terminal:

    cd src
    javac *.java
    java GUI

## How it works (so every team member can explain it)
1. **Input:** a table (PID / Arrival / Burst / Priority) + spinners for Quantum (Q) and Context Switch (CS).
   The "Test case" box + **Load** fills the table, Q and CS from `TestCases.all()` (TC1..TC6).
2. **Run:** the GUI builds a *fresh* `List<Process>` from the table (the schedulers mutate the processes,
   so a new list is created for every run) and calls `new ACSScheduler().run(...)` and/or
   `new SJFScheduler().run(...)` - the same calls `Main` makes.
3. **Trace capture:** both schedulers already print the per-time-step trace, the process table and the
   averages to `System.out`. Instead of editing them, `GUI.runOne()` temporarily redirects `System.out`
   into a buffer, runs the scheduler, restores `System.out`, and shows the captured text in the
   **Trace (time steps)** tab.
4. **Results tab:** built from the returned `Scheduler.Result` (finish / turnaround / waiting / response per
   process, the averages, and total CS time). "Both (compare)" runs ACS and SJF on the same data.
5. **Gantt tab:** `GUI.parseGantt()` reads the captured trace lines (`time | label | ...`) and merges
   consecutive time units with the same label into blocks (CS = gray). No change to the schedulers needed.

## Notes
- SJF ignores Q, so the Q spinner is disabled when "Preemptive SJF" is selected.
- Input validation: whole numbers only, unique PIDs, arrival >= 0, burst > 0, Q > 0.
- Known limitation: the Gantt parser depends on the trace print format. If someone changes the
  `System.out.println` format in `TracePrinter` / `SJFScheduler`, update the regex `ROW` in `GUI.java`.
- Verified: project compiles, and the parsed Gantt for Test Case 2 (ACS) matches the assignment PDF
  (P1 0-3, CS, P2 4-7, CS, P3 8-11, CS, P2 12-15, CS, P1 16-18, CS, P3 19-20).
