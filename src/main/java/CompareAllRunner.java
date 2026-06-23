public final class CompareAllRunner {
    private CompareAllRunner() {}

    public static SimulationMetrics[] runAll(Job[] sourceJobs) {
        SimulationMetrics[] results = new SimulationMetrics[SchedulerFactory.COMPARE_ALL_ALGORITHMS.length];
        for (int i = 0; i < SchedulerFactory.COMPARE_ALL_ALGORITHMS.length; i++) {
            String algorithm = SchedulerFactory.COMPARE_ALL_ALGORITHMS[i];
            results[i] = SimulationEngine.runAlgorithm(algorithm, sourceJobs);
        }
        return results;
    }
}
