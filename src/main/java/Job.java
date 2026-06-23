import javax.swing.*;

public class Job {
    long burstTime;
    long arrivalTime;
    String processID;
    long completionTime;
    long turnaroundTime;
    long waitTime;
    JProgressBar progressBar;
    JLabel burstTimeLabel;
    int lastRemainingBurst;
    JLabel waitTimeLabel;
    int pBarValue = 0;
    int priority;
    boolean hasStarted = false;
    boolean fullyCompleted = false;
    boolean admitted = false;

    public Job(String processID, long arrivalTime, long burstTime, int priority) {
        this.processID = processID;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        lastRemainingBurst = (int) burstTime;
    }

    void finalizeMetrics() {
        turnaroundTime = completionTime - arrivalTime;
        waitTime = turnaroundTime - burstTime;
    }

    public Job copy() {
        return new Job(processID, arrivalTime, burstTime, priority);
    }

    public boolean sameProcessData(Job other) {
        return processID.equals(other.processID)
                && arrivalTime == other.arrivalTime
                && burstTime == other.burstTime
                && priority == other.priority;
    }
}
