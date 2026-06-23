import javax.swing.*;

public final class SimulationEngine {
    private SimulationEngine() {}

    public static SimulationMetrics runAlgorithm(String algorithm, Job[] sourceJobs) {
        Job[] jobs = JobCopy.deepCopy(sourceJobs);
        boolean previousFastMode = CalcSimulation.fastMode;
        CalcSimulation.fastMode = true;
        CalcSimulation.algo = algorithm;

        try {
            new CalcSimulation(jobs, jobs.length, algorithm, true);
            Scheduler policy = SchedulerFactory.create(algorithm);

            JTextArea textArea = new JTextArea();
            JTextField selectedJob = new JTextField();
            JProgressBar[] pbars = new JProgressBar[jobs.length];
            JLabel[] burstTimes = new JLabel[jobs.length];
            JLabel[] waitingTimes = new JLabel[jobs.length];
            JLabel[] priorities = new JLabel[jobs.length];
            for (int i = 0; i < jobs.length; i++) {
                pbars[i] = new JProgressBar();
                burstTimes[i] = new JLabel("0");
                waitingTimes[i] = new JLabel("0");
                priorities[i] = new JLabel("0");
            }

            SchedulingGUI.NUM_OF_PROCESSES = jobs.length;
            CPUScheduler scheduler = new CPUScheduler(
                    jobs, policy, textArea, selectedJob,
                    pbars, burstTimes, waitingTimes, priorities);
            return scheduler.simulate();
        } finally {
            CalcSimulation.fastMode = previousFastMode;
        }
    }
}
