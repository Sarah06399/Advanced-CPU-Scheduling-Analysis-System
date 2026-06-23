public class SimulationMetrics {
    public final String algorithm;
    public final long averageWaitingTime;
    public final long averageTurnaroundTime;
    public final long totalExecutionTime;

    public SimulationMetrics(String algorithm, long averageWaitingTime,
            long averageTurnaroundTime, long totalExecutionTime) {
        this.algorithm = algorithm;
        this.averageWaitingTime = averageWaitingTime;
        this.averageTurnaroundTime = averageTurnaroundTime;
        this.totalExecutionTime = totalExecutionTime;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof SimulationMetrics)) {
            return false;
        }
        SimulationMetrics metrics = (SimulationMetrics) other;
        return algorithm.equals(metrics.algorithm)
                && averageWaitingTime == metrics.averageWaitingTime
                && averageTurnaroundTime == metrics.averageTurnaroundTime
                && totalExecutionTime == metrics.totalExecutionTime;
    }
}
