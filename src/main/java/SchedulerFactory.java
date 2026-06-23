public final class SchedulerFactory {
    public static final String[] COMPARE_ALL_ALGORITHMS = {
        "FCFS",
        "Shortest Job First",
        "SRTF",
        "Round Robin",
        "Priority Scheduling"
    };

    private SchedulerFactory() {}

    public static Scheduler create(String algorithm) {
        if (algorithm.equals("FCFS")) {
            return new FCFSPolicy();
        }
        if (algorithm.equals("Round Robin")) {
            return new RoundRobinPolicy();
        }
        if (algorithm.equals("Priority Scheduling")) {
            return new PriorityPolicy();
        }
        if (algorithm.equals("SRTF")) {
            return new SRTFPolicy();
        }
        return new SJFPolicy();
    }
}
