import java.awt.*;
import javax.swing.*;

public class ProcessInputDialog extends JDialog {
    private final JTextField[][] fields;
    private boolean confirmed = false;

    public ProcessInputDialog(Frame parent, int numProcesses) {
        super(parent, "Enter Process Details", true);
        fields = new JTextField[numProcesses][4];

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints header = new GridBagConstraints();
        header.insets = new Insets(4, 4, 4, 4);
        header.gridy = 0;

        String[] columns = {"Process ID", "Arrival Time", "Burst Time", "Priority"};
        for (int col = 0; col < columns.length; col++) {
            header.gridx = col;
            panel.add(new JLabel(columns[col]), header);
        }

        GridBagConstraints row = new GridBagConstraints();
        row.insets = new Insets(4, 4, 4, 4);

        for (int i = 0; i < numProcesses; i++) {
            row.gridy = i + 1;
            String[] defaults = {"P" + (i + 1), "0", String.valueOf((i + 1) * 2), "1"};
            for (int col = 0; col < 4; col++) {
                row.gridx = col;
                fields[i][col] = new JTextField(defaults[col], 8);
                panel.add(fields[i][col], row);
            }
        }

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> {
            if (validateInput(numProcesses)) {
                confirmed = true;
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(ok);
        buttons.add(cancel);

        setLayout(new BorderLayout(10, 10));
        add(panel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    private boolean validateInput(int numProcesses) {
        for (int i = 0; i < numProcesses; i++) {
            String id = fields[i][0].getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Process ID is required for row " + (i + 1));
                return false;
            }
            try {
                long arrival = Long.parseLong(fields[i][1].getText().trim());
                long burst = Long.parseLong(fields[i][2].getText().trim());
                int priority = Integer.parseInt(fields[i][3].getText().trim());
                if (arrival < 0 || burst <= 0 || priority < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Row " + (i + 1) + ": arrival >= 0, burst > 0, priority >= 0 required.");
                    return false;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number in row " + (i + 1));
                return false;
            }
        }
        return true;
    }

    public static Job[] showDialog(Frame parent, int numProcesses) {
        ProcessInputDialog dialog = new ProcessInputDialog(parent, numProcesses);
        dialog.setVisible(true);
        if (!dialog.confirmed) {
            return null;
        }

        Job[] jobs = new Job[numProcesses];
        for (int i = 0; i < numProcesses; i++) {
            String id = dialog.fields[i][0].getText().trim();
            long arrival = Long.parseLong(dialog.fields[i][1].getText().trim());
            long burst = Long.parseLong(dialog.fields[i][2].getText().trim());
            int priority = Integer.parseInt(dialog.fields[i][3].getText().trim());
            jobs[i] = new Job(id, arrival, burst, priority);
        }
        return jobs;
    }
}
