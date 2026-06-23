import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CompareResultsDialog extends JDialog {
    public CompareResultsDialog(Frame parent, SimulationMetrics[] results) {
        super(parent, "Compare All Algorithms", true);

        String[] columns = {"Algorithm", "Avg WT", "Avg TAT", "Total Time"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (SimulationMetrics result : results) {
            model.addRow(new Object[] {
                result.algorithm,
                result.averageWaitingTime + "ms",
                result.averageTurnaroundTime + "ms",
                result.totalExecutionTime + "ms"
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Tahoma", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 14));
        JScrollPane scrollPane = new JScrollPane(table);

        JLabel title = new JLabel("Scheduling Algorithm Comparison", SwingConstants.CENTER);
        title.setFont(new Font("Tahoma", Font.BOLD, 18));

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(close);

        setLayout(new BorderLayout(10, 10));
        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(560, 320);
        setLocationRelativeTo(parent);
    }

    public static void show(Frame parent, Job[] sourceJobs) {
        SimulationMetrics[] results = CompareAllRunner.runAll(sourceJobs);
        CompareResultsDialog dialog = new CompareResultsDialog(parent, results);
        dialog.setVisible(true);
    }
}
