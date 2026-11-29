import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple Swing GUI (bonus) for the Cloud-Cluster CPU Scheduling simulator.
 *
 * It does NOT change the existing code: it calls ACSScheduler / SJFScheduler exactly like Main does,
 * and temporarily captures what they print to System.out so the same trace can be shown in the window.
 *
 * Run:  run the main() of this class (GUI.java).  Main.java (console menu) still works as before.
 */
public class GUI extends JFrame {

    // ---------- small holder classes ----------
    private static class Seg {
        final String label;
        final int start;
        int end;

        Seg(String label, int start, int end) {
            this.label = label;
            this.start = start;
            this.end = end;
        }
    }

    private static class RunOutput {
        String name;
        Scheduler.Result result;
        String text;
        List<Seg> gantt;
    }

    // ---------- Gantt chart panel ----------
    private static class GanttPanel extends JPanel {
        private static final int UNIT = 26;
        private final List<Seg> segs;

        GanttPanel(List<Seg> segs) {
            this.segs = segs;
            setBackground(Color.WHITE);
        }

        @Override
        public Dimension getPreferredSize() {
            int end = segs.isEmpty() ? 0 : segs.get(segs.size() - 1).end;
            return new Dimension(end * UNIT + 40, 80);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (Seg s : segs) {
                int x = 20 + s.start * UNIT;
                int w = (s.end - s.start) * UNIT;
                if (s.label.equals("CS")) g.setColor(Color.LIGHT_GRAY);
                else if (s.label.equals("IDLE")) g.setColor(Color.WHITE);
                else g.setColor(Color.getHSBColor((Math.abs(s.label.hashCode()) % 12) / 12f, 0.35f, 0.95f));
                g.fillRect(x, 15, w, 35);
                g.setColor(Color.BLACK);
                g.drawRect(x, 15, w, 35);
                g.drawString(s.label, x + 4, 37);
                g.drawString(String.valueOf(s.start), x, 65);
            }
            if (!segs.isEmpty()) {
                Seg last = segs.get(segs.size() - 1);
                g.drawString(String.valueOf(last.end), 20 + last.end * UNIT, 65);
            }
        }
    }

    // ---------- widgets ----------
    private final DefaultTableModel inputModel =
            new DefaultTableModel(new Object[]{"PID", "Arrival", "Burst", "Priority"}, 0);
    private final JTable inputTable = new JTable(inputModel);
    private final JComboBox<String> algoBox =
            new JComboBox<>(new String[]{"ACS", "Preemptive SJF", "Both (compare)"});
    private final JSpinner qSpin = new JSpinner(new SpinnerNumberModel(3, 1, 1000, 1));
    private final JSpinner csSpin = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
    private final JComboBox<String> caseBox = new JComboBox<>();
    private final List<TestCase> cases = TestCases.all();

    private final JTextArea traceArea = new JTextArea();
    private final JPanel resultsPanel = new JPanel();
    private final JPanel ganttPanel = new JPanel();

    public GUI() {
        super("CPU Scheduling Simulator - SJF & ACS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // top bar: algorithm + Q + CS + test case loader
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Algorithm:"));
        top.add(algoBox);
        top.add(new JLabel("Quantum (Q):"));
        top.add(qSpin);
        top.add(new JLabel("Context switch (CS):"));
        top.add(csSpin);
        top.add(new JLabel("   Test case:"));
        for (TestCase tc : cases) caseBox.addItem(tc.name + " - " + tc.description);
        top.add(caseBox);
        JButton load = new JButton("Load");
        top.add(load);
        add(top, BorderLayout.NORTH);

        // left: process table
        JPanel left = new JPanel(new BorderLayout(4, 4));
        left.setBorder(BorderFactory.createTitledBorder("Processes"));
        left.add(new JScrollPane(inputTable), BorderLayout.CENTER);
        JPanel rowBtns = new JPanel(new GridLayout(1, 2, 4, 4));
        JButton addRow = new JButton("Add row");
        JButton delRow = new JButton("Remove row");
        rowBtns.add(addRow);
        rowBtns.add(delRow);
        left.add(rowBtns, BorderLayout.SOUTH);
        left.setPreferredSize(new Dimension(300, 0));
        add(left, BorderLayout.WEST);

        // center: output tabs
        traceArea.setEditable(false);
        traceArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        ganttPanel.setLayout(new BoxLayout(ganttPanel, BoxLayout.Y_AXIS));
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Results", new JScrollPane(resultsPanel));
        tabs.add("Trace (time steps)", new JScrollPane(traceArea));
        tabs.add("Gantt chart", new JScrollPane(ganttPanel));
        add(tabs, BorderLayout.CENTER);

        // bottom: run button
        JButton run = new JButton("Run");
        run.setFont(run.getFont().deriveFont(Font.BOLD, 14f));
        JPanel bottom = new JPanel();
        bottom.add(run);
        add(bottom, BorderLayout.SOUTH);

        // actions
        load.addActionListener(e -> loadSelectedCase());
        addRow.addActionListener(e ->
                inputModel.addRow(new Object[]{"P" + (inputModel.getRowCount() + 1), 0, 1, 1}));
        delRow.addActionListener(e -> {
            int row = inputTable.getSelectedRow();
            if (row >= 0) inputModel.removeRow(row);
        });
        algoBox.addActionListener(e -> qSpin.setEnabled(algoBox.getSelectedIndex() != 1)); // SJF ignores Q
        run.addActionListener(e -> onRun());

        loadSelectedCase(); // start with Test Case 1 loaded
    }

    // ---------- loading a built-in test case ----------
    private void loadSelectedCase() {
        TestCase tc = cases.get(caseBox.getSelectedIndex());
        inputModel.setRowCount(0);
        for (Process p : tc.fresh())
            inputModel.addRow(new Object[]{p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()});
        qSpin.setValue(tc.quantum);
        csSpin.setValue(tc.cs);
    }

    // ---------- read the table into a FRESH list of Process objects (schedulers mutate them) ----------
    private List<Process> readProcesses() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        List<Process> list = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < inputModel.getRowCount(); i++) {
            String pid = inputModel.getValueAt(i, 0).toString().trim();
            int arrival = Integer.parseInt(inputModel.getValueAt(i, 1).toString().trim());
            int burst = Integer.parseInt(inputModel.getValueAt(i, 2).toString().trim());
            int priority = Integer.parseInt(inputModel.getValueAt(i, 3).toString().trim());
            if (pid.isEmpty() || !ids.add(pid)) throw new IllegalArgumentException("PIDs must be unique and not empty.");
            if (arrival < 0 || burst <= 0) throw new IllegalArgumentException("Arrival must be >= 0 and burst must be > 0.");
            list.add(new Process(pid, arrival, burst, priority));
        }
        if (list.isEmpty()) throw new IllegalArgumentException("Add at least one process.");
        return list;
    }

    // ---------- Run button ----------
    private void onRun() {
        int q = (Integer) qSpin.getValue();
        int cs = (Integer) csSpin.getValue();
        int algo = algoBox.getSelectedIndex(); // 0=ACS, 1=SJF, 2=both

        List<RunOutput> outputs = new ArrayList<>();
        try {
            if (algo == 0 || algo == 2) outputs.add(runOne(new ACSScheduler(), readProcesses(), q, cs));
            if (algo == 1 || algo == 2) outputs.add(runOne(new SJFScheduler(), readProcesses(), 1, cs));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter whole numbers in the table.");
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        showOutputs(outputs, q, cs);
    }

    /** Runs a scheduler exactly as Main does, but captures what it prints to System.out. */
    private RunOutput runOne(Scheduler scheduler, List<Process> procs, int q, int cs) {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        RunOutput out = new RunOutput();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            out.result = scheduler.run(procs, q, cs);
            System.out.flush();
        } finally {
            System.setOut(oldOut);
        }
        out.name = scheduler.getName();
        out.text = buffer.toString(StandardCharsets.UTF_8);
        out.gantt = parseGantt(out.text);
        return out;
    }

    // ---------- build the Gantt segments from the printed trace ----------
    // ACS rows : "3     | P2       | Tier 1: ..."      SJF rows : "3 | P2 | 5"   "3 | CS (P1 -> P2) | -"   "5idle-"
    private static final Pattern ROW =
            Pattern.compile("^(\\d+)\\s*\\|\\s*(CS|IDLE|[^|\\s]+)(?:\\s*\\([^)]*\\))?\\s*\\|");
    private static final Pattern SJF_IDLE = Pattern.compile("^(\\d+)idle-");

    private static List<Seg> parseGantt(String text) {
        List<Seg> segs = new ArrayList<>();
        for (String line : text.split("\\R")) {
            int time;
            String label;
            Matcher m = ROW.matcher(line);
            Matcher idle = SJF_IDLE.matcher(line);
            if (m.find()) {
                time = Integer.parseInt(m.group(1));
                label = m.group(2);
            } else if (idle.find()) {
                time = Integer.parseInt(idle.group(1));
                label = "IDLE";
            } else {
                continue;
            }
            Seg last = segs.isEmpty() ? null : segs.get(segs.size() - 1);
            if (last != null && last.label.equals(label) && last.end == time) last.end = time + 1;
            else segs.add(new Seg(label, time, time + 1));
        }
        return segs;
    }

    // ---------- show everything in the tabs ----------
    private void showOutputs(List<RunOutput> outputs, int q, int cs) {
        resultsPanel.removeAll();
        ganttPanel.removeAll();
        StringBuilder trace = new StringBuilder();

        for (RunOutput o : outputs) {
            // results table
            DefaultTableModel model = new DefaultTableModel(new Object[]{
                    "PID", "Arrival", "Burst", "Priority", "Finish", "Turnaround", "Waiting", "Response"}, 0);
            for (Process p : o.result.processes)
                model.addRow(new Object[]{p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority(),
                        p.getFinishTime(), p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime()});
            JTable table = new JTable(model);
            table.setEnabled(false);

            JPanel box = new JPanel(new BorderLayout());
            box.setBorder(new TitledBorder(o.name + "   (Q=" + q + ", CS=" + cs + ")"));
            box.add(table.getTableHeader(), BorderLayout.NORTH);
            box.add(table, BorderLayout.CENTER);
            box.add(new JLabel(String.format(
                    "  Avg Turnaround: %.2f    Avg Waiting: %.2f    Avg Response: %.2f    Total CS time: %d",
                    o.result.avgTurnaroundTime, o.result.avgWaitingTime, o.result.avgResponse,
                    o.result.totalCsTime)), BorderLayout.SOUTH);
            box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40 + 20 * (model.getRowCount() + 2)));
            resultsPanel.add(box);

            // gantt
            JScrollPane gs = new JScrollPane(new GanttPanel(o.gantt));
            gs.setBorder(new TitledBorder(o.name));
            gs.setPreferredSize(new Dimension(0, 130));
            gs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
            ganttPanel.add(gs);

            // trace text
            trace.append(o.text).append("\n\n");
        }

        traceArea.setText(trace.toString());
        traceArea.setCaretPosition(0);
        resultsPanel.revalidate();
        resultsPanel.repaint();
        ganttPanel.revalidate();
        ganttPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().setVisible(true));
    }
}
