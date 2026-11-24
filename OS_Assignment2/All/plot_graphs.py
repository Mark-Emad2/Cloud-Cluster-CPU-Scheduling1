"""
Requirement 3 graphs. Reads results/sweep_*.csv (made by `java -cp out ExperimentSweep`) and writes PNGs to graphs/.
For every test case and scheduler: 2 rows x 2 columns
   row 1: x = Context Switch cost, one line per Q      row 2: x = Quantum Q, one line per CS
   col 1: average waiting time                         col 2: average turnaround time
Also graphs/tier2_tradeoff.png: ACS vs plain Round Robin (= no Tier 2) vs SJF for utilization and response time.
Run:  python plot_graphs.py      (needs matplotlib)
"""
import csv, os
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

os.makedirs("graphs", exist_ok=True)

def load(path):
    return list(csv.DictReader(open(path)))

def pick(rows, case, **kw):
    return [r for r in rows if r["case"] == case and all(r[k] == str(v) for k, v in kw.items())]

for sched in ("SJF", "ACS"):
    rows = load(f"results/sweep_{sched}.csv")
    cases = sorted({r["case"] for r in rows})
    for case in cases:
        fig, ax = plt.subplots(2, 2, figsize=(11, 7.5))
        for col, (metric, label) in enumerate((("avgWT", "Average waiting time"), ("avgTAT", "Average turnaround time"))):
            for q in (2, 3, 4, 5):                                   # row 1: CS on x, line per Q
                pts = sorted(pick(rows, case, Q=q), key=lambda r: int(r["CS"]))
                ax[0][col].plot([int(r["CS"]) for r in pts], [float(r[metric]) for r in pts], marker="o", label=f"Q={q}")
            ax[0][col].set_xlabel("Context switch cost (CS)"); ax[0][col].set_ylabel(label + " (time units)")
            ax[0][col].set_xticks([0, 1, 2, 3]); ax[0][col].legend(); ax[0][col].grid(alpha=.3)
            for cs in (0, 1, 2, 3):                                  # row 2: Q on x, line per CS
                pts = sorted(pick(rows, case, CS=cs), key=lambda r: int(r["Q"]))
                ax[1][col].plot([int(r["Q"]) for r in pts], [float(r[metric]) for r in pts], marker="s", label=f"CS={cs}")
            ax[1][col].set_xlabel("Time quantum (Q)"); ax[1][col].set_ylabel(label + " (time units)")
            ax[1][col].set_xticks([2, 3, 4, 5]); ax[1][col].legend(); ax[1][col].grid(alpha=.3)
        note = "  (SJF ignores Q, so its Q lines are flat)" if sched == "SJF" else ""
        fig.suptitle(f"{case} - {sched}: effect of CS and Q{note}")
        fig.tight_layout()
        fig.savefig(f"graphs/{case}_{sched}.png", dpi=130)
        plt.close(fig)

# ---- Tier 2 trade-off: utilization vs response time, Q=3, CS=1 ----
rows = load("results/sweep_all.csv")
cases = sorted({r["case"] for r in rows})
names = {"SJF": "SJF", "ACS": "ACS (with Tier 2)", "RR": "Round Robin (no Tier 2)"}
fig, ax = plt.subplots(1, 2, figsize=(12, 4.5))
width = 0.27
for i, s in enumerate(("SJF", "ACS", "RR")):
    util = [float([r for r in rows if r["scheduler"] == s and r["case"] == c and r["Q"] == "3" and r["CS"] == "1"][0]["cpuUtil"]) * 100 for c in cases]
    rt = [float([r for r in rows if r["scheduler"] == s and r["case"] == c and r["Q"] == "3" and r["CS"] == "1"][0]["avgRT"]) for c in cases]
    xs = [k + (i - 1) * width for k in range(len(cases))]
    ax[0].bar(xs, util, width, label=names[s]); ax[1].bar(xs, rt, width, label=names[s])
for a, t in zip(ax, ("CPU utilization (%)", "Average response time (time units)")):
    a.set_xticks(range(len(cases))); a.set_xticklabels(cases); a.set_ylabel(t); a.grid(axis="y", alpha=.3); a.legend()
ax[0].set_ylim(60, 100)
fig.suptitle("Tier 2 trade-off at Q=3, CS=1: CPU utilization vs response time")
fig.tight_layout(); fig.savefig("graphs/tier2_tradeoff.png", dpi=130)
print("graphs written to graphs/:", ", ".join(sorted(os.listdir("graphs"))))
