import javax.swing.*;

public class ComputationThread implements Runnable {
    Scheduler policy;
    Thread t;
    Job job;
    JTextField textField;
    JTextArea readyQueue;
    JProgressBar pbar;
    JLabel burstTime;
    int burstUnitsExecuted;

    ComputationThread(Job job, Scheduler policy, JTextArea readyQueue, JTextField textField,
            JProgressBar pbar, JLabel burstTime) {
        this.policy = policy;
        t = new Thread(this);
        this.job = job;
        this.readyQueue = readyQueue;
        this.textField = textField;
        this.pbar = pbar;
        this.burstTime = burstTime;
        burstUnitsExecuted = 0;
    }

    public void assignJob(Job job) {
        this.job = job;
    }

    public void run() {
        policy.allocateCPU(job);
        burstUnitsExecuted = 0;
        job.fullyCompleted = false;

        if (CalcSimulation.algo.equals("SRTF")) {
            runSRTFUnit();
        } else if (CalcSimulation.algo.equals("FCFS")
                || CalcSimulation.algo.equals("Priority Scheduling")
                || CalcSimulation.algo.equals("Shortest Job First")) {
            runNonPreemptiveBurst();
        } else if (CalcSimulation.algo.equals("Round Robin")) {
            runRoundRobinSlice();
        }
    }

    private void runNonPreemptiveBurst() {
        int max = (int) job.burstTime;

        pbar.setMinimum(0);
        pbar.setMaximum(max);
        pbar.setValue(0);
        readyQueue.setText(policy.getRemainingProcesses());

        int remainingBurstTime = (int) job.burstTime;
        for (int i = 0; i < max; i++) {
            pbar.setValue(i);
            sleepIfNeeded();
            synchronized (this) {
                textField.setText(job.processID);
            }
            remainingBurstTime--;
            burstTime.setText(remainingBurstTime + "ms");
        }

        burstUnitsExecuted = max;
        job.lastRemainingBurst = 0;
        job.fullyCompleted = true;
    }

    private void runSRTFUnit() {
        int max = (int) job.burstTime;
        int executed = max - job.lastRemainingBurst;

        pbar.setMinimum(0);
        pbar.setMaximum(max);
        pbar.setValue(executed);
        readyQueue.setText(policy.getRemainingProcesses());

        sleepIfNeeded();
        synchronized (this) {
            textField.setText(job.processID);
        }

        job.lastRemainingBurst--;
        burstTime.setText(job.lastRemainingBurst + "ms");
        pbar.setValue(executed + 1);

        burstUnitsExecuted = 1;
        if (job.lastRemainingBurst <= 0) {
            job.lastRemainingBurst = 0;
            job.fullyCompleted = true;
        }
    }

    private void runRoundRobinSlice() {
        int min = job.pBarValue;
        int max = (int) job.burstTime;

        pbar.setMinimum(0);
        pbar.setMaximum(max);

        int remainingBurstTime = job.lastRemainingBurst;
        int unitsThisSlice = (int) Math.min(RoundRobinPolicy.TIME_QUANTUM, remainingBurstTime);

        readyQueue.setText(policy.getRemainingProcesses());

        for (int u = 0; u < unitsThisSlice; u++) {
            int progress = min + u;
            pbar.setValue(progress);
            sleepIfNeeded();
            synchronized (this) {
                textField.setText(job.processID);
            }
            remainingBurstTime--;
            burstTime.setText(remainingBurstTime + "ms");
        }

        burstUnitsExecuted = unitsThisSlice;
        job.pBarValue = min + unitsThisSlice;

        if (remainingBurstTime <= 0) {
            job.lastRemainingBurst = 0;
            job.fullyCompleted = true;
        } else {
            job.lastRemainingBurst = remainingBurstTime;
        }

        readyQueue.setText(policy.getRemainingProcesses());
    }

    private void sleepIfNeeded() {
        if (!CalcSimulation.fastMode) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException ex) {}
        }
    }
}
