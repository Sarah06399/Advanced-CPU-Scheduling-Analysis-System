
import java.awt.Color;
import javax.swing.*;

public class CPUScheduler extends Thread {
    Job[] jobBatch;
    Scheduler policy;
    JTextArea textArea;
    JTextField textField;
    JProgressBar[] pbars;
    JLabel[] burstTimes;
    JLabel[] waitingTimes, priorities;
    private long currentSimTime = 0;

    public CPUScheduler(Job[] jobBatch, Scheduler policy, JTextArea textArea, JTextField textField, JProgressBar[] pbars,
            JLabel[] burstTimes, JLabel[] waitingTimes, JLabel[] priorities) {
        this.jobBatch = jobBatch;
        this.policy = policy;
        this.textArea = textArea;
        this.textField = textField;
        this.pbars = pbars;
        this.burstTimes = burstTimes;
        this.waitingTimes = waitingTimes;
        this.priorities = priorities;
    }

    private void waitUntil(long targetTime) {
        if (currentSimTime < targetTime) {
            if (!CalcSimulation.fastMode) {
                try {
                    Thread.sleep(targetTime - currentSimTime);
                } catch (InterruptedException e) {}
            }
            currentSimTime = targetTime;
        }
    }

    private void setupJobs() {
        for (int i = 0; i < jobBatch.length; i++) {
            jobBatch[i].progressBar = pbars[i];
            jobBatch[i].burstTimeLabel = burstTimes[i];
            jobBatch[i].waitTimeLabel = waitingTimes[i];
            jobBatch[i].admitted = false;
            jobBatch[i].hasStarted = false;
            jobBatch[i].fullyCompleted = false;
            jobBatch[i].lastRemainingBurst = (int) jobBatch[i].burstTime;
            jobBatch[i].pBarValue = 0;
            priorities[i].setText(String.valueOf(jobBatch[i].priority));
        }
    }

    private Job[] collectPendingArrivals() {
        int count = 0;
        for (Job job : jobBatch) {
            if (!job.admitted && !job.fullyCompleted && job.arrivalTime <= currentSimTime) {
                count++;
            }
        }
        Job[] pending = new Job[count];
        int index = 0;
        for (Job job : jobBatch) {
            if (!job.admitted && !job.fullyCompleted && job.arrivalTime <= currentSimTime) {
                pending[index++] = job;
            }
        }
        return pending;
    }

    private void admitArrivedJobsFcfs(FCFSPolicy readyQueue) {
        Job[] pending = collectPendingArrivals();
        java.util.Arrays.sort(pending, (left, right) -> {
            if (left.arrivalTime != right.arrivalTime) {
                return Long.compare(left.arrivalTime, right.arrivalTime);
            }
            return left.processID.compareTo(right.processID);
        });
        for (Job job : pending) {
            readyQueue.enqueue(job);
            job.admitted = true;
        }
    }

    private void admitArrivedJobs(Scheduler readyQueue) {
        for (Job job : jobBatch) {
            if (!job.admitted && !job.fullyCompleted && job.arrivalTime <= currentSimTime) {
                readyQueue.enqueue(job);
                job.admitted = true;
            }
        }
    }

    private boolean hasPendingArrivals() {
        for (Job job : jobBatch) {
            if (!job.admitted && !job.fullyCompleted) {
                return true;
            }
        }
        return false;
    }

    private long nextArrivalTime() {
        long next = Long.MAX_VALUE;
        for (Job job : jobBatch) {
            if (!job.admitted && !job.fullyCompleted) {
                next = Math.min(next, job.arrivalTime);
            }
        }
        return next;
    }

    private void idleUntilWork(Scheduler readyQueue) {
        while (readyQueue.isEmpty() && hasPendingArrivals()) {
            waitUntil(nextArrivalTime());
            admitArrivedJobs(readyQueue);
        }
    }

    private int countCompleted() {
        int completed = 0;
        for (Job job : jobBatch) {
            if (job.fullyCompleted) {
                completed++;
            }
        }
        return completed;
    }

    private void updateWaitLabel(Job job) {
        if (job.waitTimeLabel != null) {
            job.waitTimeLabel.setText(job.waitTime + "ms");
        }
    }

    private void runJobSlice(Job job, JProgressBar pbar, JLabel burstTime) {
        if (!job.hasStarted) {
            waitUntil(job.arrivalTime);
            job.hasStarted = true;
        }

        ComputationThread cpu = new ComputationThread(job, policy, textArea, textField, pbar, burstTime);
        cpu.t.start();
        try {
            cpu.t.join();
        } catch (InterruptedException ex) {}

        currentSimTime += cpu.burstUnitsExecuted;

        if (job.fullyCompleted) {
            job.completionTime = currentSimTime;
            job.finalizeMetrics();
            updateWaitLabel(job);
        }
    }

    private void runFCFS() {
        setupJobs();
        FCFSPolicy fcfsPolicy = (FCFSPolicy) policy;
        while (countCompleted() < jobBatch.length) {
            admitArrivedJobsFcfs(fcfsPolicy);
            idleUntilWork(fcfsPolicy);
            if (fcfsPolicy.isEmpty()) {
                break;
            }
            Job job = fcfsPolicy.dequeue();
            runJobSlice(job, job.progressBar, job.burstTimeLabel);
        }
    }

    private void runRoundRobin() {
        setupJobs();
        while (countCompleted() < jobBatch.length) {
            admitArrivedJobs(policy);
            idleUntilWork(policy);
            if (policy.isEmpty()) {
                continue;
            }
            Job job = policy.dequeue();
            runJobSlice(job, job.progressBar, job.burstTimeLabel);
            if (!job.fullyCompleted) {
                policy.enqueue(job);
            }
        }
    }

    private void runPriorityScheduling() {
        setupJobs();
        while (countCompleted() < jobBatch.length) {
            admitArrivedJobs(policy);
            idleUntilWork(policy);
            if (policy.isEmpty()) {
                continue;
            }
            Job job = policy.dequeue();
            runJobSlice(job, job.progressBar, job.burstTimeLabel);
        }
    }

    private void runSJF() {
        setupJobs();
        while (countCompleted() < jobBatch.length) {
            admitArrivedJobs(policy);
            idleUntilWork(policy);
            if (policy.isEmpty()) {
                continue;
            }
            Job job = policy.dequeue();
            runJobSlice(job, job.progressBar, job.burstTimeLabel);
        }
    }

    private void runSRTF() {
        setupJobs();
        while (countCompleted() < jobBatch.length) {
            admitArrivedJobs(policy);
            idleUntilWork(policy);
            if (policy.isEmpty()) {
                continue;
            }

            Job job = policy.dequeue();
            if (!job.hasStarted) {
                waitUntil(job.arrivalTime);
                job.hasStarted = true;
            }

            ComputationThread cpu = new ComputationThread(job, policy, textArea, textField,
                    job.progressBar, job.burstTimeLabel);
            cpu.t.start();
            try {
                cpu.t.join();
            } catch (InterruptedException ex) {}

            currentSimTime += cpu.burstUnitsExecuted;
            textArea.setText(policy.getRemainingProcesses());

            if (job.fullyCompleted) {
                job.completionTime = currentSimTime;
                job.finalizeMetrics();
                updateWaitLabel(job);
            } else {
                policy.enqueue(job);
            }
        }
    }

    private SimulationMetrics buildMetrics() {
        long avgWaitTime = 0;
        long avgTurnaroundTime = 0;
        for (Job job : jobBatch) {
            avgWaitTime += job.waitTime;
            avgTurnaroundTime += job.turnaroundTime;
        }
        avgWaitTime /= jobBatch.length;
        avgTurnaroundTime /= jobBatch.length;
        return new SimulationMetrics(CalcSimulation.algo, avgWaitTime, avgTurnaroundTime, currentSimTime);
    }

    private void executeAlgorithm() {
        currentSimTime = 0;
        if (CalcSimulation.algo.equals("FCFS")) {
            runFCFS();
        } else if (CalcSimulation.algo.equals("Round Robin")) {
            runRoundRobin();
        } else if (CalcSimulation.algo.equals("Priority Scheduling")) {
            runPriorityScheduling();
        } else if (CalcSimulation.algo.equals("SRTF")) {
            runSRTF();
        } else if (CalcSimulation.algo.equals("Shortest Job First")) {
            runSJF();
        } else {
            runSJF();
        }
    }

    public SimulationMetrics simulate() {
        executeAlgorithm();
        return buildMetrics();
    }

    private void printResults() {
        SimulationMetrics metrics = buildMetrics();
        textField.setText("Idle");
        textField.setForeground(Color.red);

        CalcSimulation.avgWaitField.setText(metrics.averageWaitingTime + "ms");
        CalcSimulation.avgServeField.setText(metrics.averageTurnaroundTime + "ms");
        CalcSimulation.totalExecField.setText(metrics.totalExecutionTime + "ms");

        System.out.println("=== Simulation Results ===");
        System.out.println("Algorithm: " + metrics.algorithm);
        for (Job job : jobBatch) {
            System.out.println(job.processID
                    + " | Arrival: " + job.arrivalTime
                    + " | Burst: " + job.burstTime
                    + " | Completion: " + job.completionTime
                    + " | Turnaround: " + job.turnaroundTime
                    + " | Waiting: " + job.waitTime);
        }
        System.out.println("Average Waiting Time: " + metrics.averageWaitingTime + "ms");
        System.out.println("Average Turnaround Time: " + metrics.averageTurnaroundTime + "ms");
        System.out.println("Total Execution Time: " + metrics.totalExecutionTime + "ms");
    }

    public void run() {
        executeAlgorithm();
        printResults();
    }
}
