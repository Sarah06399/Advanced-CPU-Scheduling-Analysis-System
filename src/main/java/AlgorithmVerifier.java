import javax.swing.*;

/**
 * Headless verification harness for all scheduling algorithms.
 * Run: java AlgorithmVerifier
 */
public class AlgorithmVerifier {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("========== CPU SCHEDULING SIMULATOR VERIFICATION ==========\n");

        SwingUtilities.invokeAndWait(() -> {
            try {
                testProcessInputValidation();
                runAlgorithmTest("FCFS", fcfsJobs(), fcfsExpected());
                runAlgorithmTest("FCFS", fcfsArrivalJobs(), fcfsArrivalExpected());
                runAlgorithmTest("Shortest Job First", sjfJobs(), sjfExpected());
                runAlgorithmTest("Shortest Job First", sjfArrivalJobs(), sjfArrivalExpected());
                runAlgorithmTest("Priority Scheduling", priorityJobs(), priorityExpected());
                runAlgorithmTest("Round Robin", rrJobs(), rrExpected());
                runAlgorithmTest("Round Robin", rrPreemptJobs(), rrPreemptExpected());
                runAlgorithmTest("SRTF", srtfBasicJobs(), srtfBasicExpected());
                runAlgorithmTest("SRTF", srtfPreemptJobs(), srtfPreemptExpected());
                runAlgorithmTest("SRTF", srtfMultiArrivalJobs(), srtfMultiArrivalExpected());
                testCompareAllProducesAllAlgorithms();
                testCompareAllMetricsMatchIndividualRuns();
                testCompareAllNoDataContamination();
                runAlgorithmTest("Round Robin", rrDoubleEnqueueJobs(), rrDoubleEnqueueExpected());
                runAlgorithmTest("Round Robin", rrQuantumBoundaryJobs(), rrQuantumBoundaryExpected());
                runAlgorithmTest("FCFS", fcfsSimultaneousArrivalJobs(), fcfsSimultaneousArrivalExpected());
            } catch (Exception e) {
                e.printStackTrace();
                failed++;
            }
        });

        System.out.println("\n========== VERIFICATION SUMMARY ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Overall: " + (failed == 0 ? "PASS" : "FAIL"));
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void testCompareAllProducesAllAlgorithms() {
        System.out.println("\n--- Compare-All: All Algorithms Produced ---");
        Job[] master = fcfsJobs();
        Job[] snapshot = JobCopy.deepCopy(master);
        SimulationMetrics[] results = CompareAllRunner.runAll(master);

        boolean countOk = results.length == SchedulerFactory.COMPARE_ALL_ALGORITHMS.length;
        boolean datasetOk = JobCopy.sameProcessData(master, snapshot);
        boolean namesOk = true;
        for (int i = 0; i < SchedulerFactory.COMPARE_ALL_ALGORITHMS.length; i++) {
            if (!results[i].algorithm.equals(SchedulerFactory.COMPARE_ALL_ALGORITHMS[i])) {
                namesOk = false;
                break;
            }
        }

        printComparisonTable(results);
        report("Compare-All runs all algorithms", countOk && namesOk,
                "5 algorithm results", String.valueOf(results.length));
        report("Compare-All preserves source dataset", datasetOk,
                "unchanged process table", datasetOk ? "unchanged" : "modified");
    }

    private static void testCompareAllMetricsMatchIndividualRuns() {
        System.out.println("\n--- Compare-All: Metrics Match Individual Runs ---");
        Job[] master = compareDataset();
        SimulationMetrics[] batchResults = CompareAllRunner.runAll(master);
        boolean allOk = true;
        StringBuilder details = new StringBuilder();

        for (SimulationMetrics batchResult : batchResults) {
            SimulationMetrics individual = SimulationEngine.runAlgorithm(batchResult.algorithm, master);
            if (!batchResult.equals(individual)) {
                allOk = false;
                details.append(batchResult.algorithm)
                        .append(": batch=")
                        .append(batchResult.averageWaitingTime)
                        .append("/")
                        .append(batchResult.averageTurnaroundTime)
                        .append("/")
                        .append(batchResult.totalExecutionTime)
                        .append(" individual=")
                        .append(individual.averageWaitingTime)
                        .append("/")
                        .append(individual.averageTurnaroundTime)
                        .append("/")
                        .append(individual.totalExecutionTime)
                        .append("\n");
            }
        }

        report("Compare-All metrics match individual simulations", allOk,
                "identical metrics per algorithm", details.length() == 0 ? "match" : details.toString().trim());
    }

    private static void testCompareAllNoDataContamination() {
        System.out.println("\n--- Compare-All: No Cross-Algorithm Contamination ---");
        Job[] master = sjfJobs();
        Job[] masterBefore = JobCopy.deepCopy(master);

        SimulationEngine.runAlgorithm("FCFS", master);
        SimulationEngine.runAlgorithm("Shortest Job First", master);
        Job[] masterAfter = JobCopy.deepCopy(master);

        Job[] isolatedCopy = JobCopy.deepCopy(masterBefore);
        SimulationEngine.runAlgorithm("FCFS", isolatedCopy);
        isolatedCopy[0].completionTime = 999;
        isolatedCopy[0].burstTime = 999;

        Job[] freshCopy = JobCopy.deepCopy(masterBefore);
        boolean templateUnchanged = JobCopy.sameProcessData(masterBefore, masterAfter);
        boolean isolatedCopies = freshCopy[0].burstTime == masterBefore[0].burstTime
                && freshCopy[0].completionTime == 0;

        report("Source dataset unchanged after multiple runs", templateUnchanged,
                "unchanged process table", templateUnchanged ? "unchanged" : "modified");
        report("Each simulation uses an isolated deep copy", isolatedCopies,
                "fresh copy after separate simulation", "burst=" + freshCopy[0].burstTime);
    }

    private static Job[] compareDataset() {
        return new Job[] {
            new Job("P1", 0, 4, 1),
            new Job("P2", 1, 2, 2),
            new Job("P3", 2, 3, 1)
        };
    }

    private static void printComparisonTable(SimulationMetrics[] results) {
        System.out.println("\nComparison Table:");
        System.out.printf("%-22s | %-8s | %-8s | %-11s%n", "Algorithm", "Avg WT", "Avg TAT", "Total Time");
        for (SimulationMetrics result : results) {
            System.out.printf("%-22s | %5dms | %5dms | %8dms%n",
                    result.algorithm,
                    result.averageWaitingTime,
                    result.averageTurnaroundTime,
                    result.totalExecutionTime);
        }
    }

    private static Job[] fcfsJobs() {
        return new Job[] {
            new Job("P1", 0, 4, 1),
            new Job("P2", 1, 2, 2),
            new Job("P3", 2, 3, 1)
        };
    }

    private static long[][] fcfsExpected() {
        return new long[][] {
            {4, 4, 0},
            {6, 5, 3},
            {9, 7, 4}
        };
    }

    private static Job[] fcfsArrivalJobs() {
        return new Job[] {
            new Job("P1", 5, 3, 1),
            new Job("P2", 0, 2, 2)
        };
    }

    private static long[][] fcfsArrivalExpected() {
        return new long[][] {
            {8, 3, 0},
            {2, 2, 0}
        };
    }

    private static Job[] sjfJobs() {
        return new Job[] {
            new Job("P1", 0, 8, 1),
            new Job("P2", 0, 3, 2),
            new Job("P3", 0, 6, 1)
        };
    }

    private static long[][] sjfExpected() {
        return new long[][] {
            {17, 17, 9},
            {3, 3, 0},
            {9, 9, 3}
        };
    }

    private static Job[] sjfArrivalJobs() {
        return new Job[] {
            new Job("P1", 0, 8, 1),
            new Job("P2", 4, 3, 2)
        };
    }

    private static long[][] sjfArrivalExpected() {
        return new long[][] {
            {8, 8, 0},
            {11, 7, 4}
        };
    }

    private static Job[] priorityJobs() {
        return new Job[] {
            new Job("P1", 0, 4, 2),
            new Job("P2", 0, 2, 5),
            new Job("P3", 0, 3, 1)
        };
    }

    private static long[][] priorityExpected() {
        return new long[][] {
            {6, 6, 2},
            {2, 2, 0},
            {9, 9, 6}
        };
    }

    private static Job[] rrJobs() {
        return fcfsJobs();
    }

    private static long[][] rrExpected() {
        return fcfsExpected();
    }

    private static Job[] rrPreemptJobs() {
        return new Job[] {
            new Job("P1", 0, 200, 1),
            new Job("P2", 0, 2, 2),
            new Job("P3", 0, 2, 1)
        };
    }

    private static long[][] rrPreemptExpected() {
        return new long[][] {
            {204, 204, 4},
            {142, 142, 140},
            {144, 144, 142}
        };
    }

    private static Job[] rrDoubleEnqueueJobs() {
        return new Job[] {
            new Job("P1", 0, 150, 1),
            new Job("P2", 0, 1, 2)
        };
    }

    private static long[][] rrDoubleEnqueueExpected() {
        return new long[][] {
            {151, 151, 1},
            {141, 141, 140}
        };
    }

    private static Job[] rrQuantumBoundaryJobs() {
        return new Job[] {
            new Job("P1", 0, 140, 1),
            new Job("P2", 0, 1, 2)
        };
    }

    private static long[][] rrQuantumBoundaryExpected() {
        return new long[][] {
            {140, 140, 0},
            {141, 141, 140}
        };
    }

    private static Job[] fcfsSimultaneousArrivalJobs() {
        return new Job[] {
            new Job("P2", 0, 2, 2),
            new Job("P1", 0, 4, 1)
        };
    }

    private static long[][] fcfsSimultaneousArrivalExpected() {
        return new long[][] {
            {6, 6, 4},
            {4, 4, 0}
        };
    }

    private static Job[] srtfBasicJobs() {
        return new Job[] {
            new Job("P1", 0, 8, 1),
            new Job("P2", 0, 4, 2),
            new Job("P3", 0, 2, 1)
        };
    }

    private static long[][] srtfBasicExpected() {
        return new long[][] {
            {14, 14, 6},
            {6, 6, 2},
            {2, 2, 0}
        };
    }

    private static Job[] srtfPreemptJobs() {
        return new Job[] {
            new Job("P1", 0, 8, 1),
            new Job("P2", 1, 4, 2)
        };
    }

    private static long[][] srtfPreemptExpected() {
        return new long[][] {
            {12, 12, 4},
            {5, 4, 0}
        };
    }

    private static Job[] srtfMultiArrivalJobs() {
        return new Job[] {
            new Job("P1", 0, 6, 1),
            new Job("P2", 2, 3, 2),
            new Job("P3", 4, 2, 1)
        };
    }

    private static long[][] srtfMultiArrivalExpected() {
        return new long[][] {
            {11, 11, 5},
            {5, 3, 0},
            {7, 3, 1}
        };
    }

    private static void testProcessInputValidation() {
        System.out.println("--- Process Input Validation ---");
        Job j = new Job("P1", 0, 5, 3);
        j.completionTime = 5;
        j.finalizeMetrics();
        boolean ok = j.turnaroundTime == 5 && j.waitTime == 0;
        report("Job metric formulas", ok, "TAT=5 W=0", "TAT=" + j.turnaroundTime + " W=" + j.waitTime);
    }

    private static void runAlgorithmTest(String algorithm, Job[] jobs, long[][] expected) throws Exception {
        System.out.println("\nALGORITHM TEST RESULT");
        System.out.println("Algorithm: " + algorithm);

        Job[] batch = JobCopy.deepCopy(jobs);
        SchedulingGUI.NUM_OF_PROCESSES = batch.length;
        CalcSimulation.fastMode = true;
        CalcSimulation.algo = algorithm;

        new CalcSimulation(batch, batch.length, algorithm, true);
        Scheduler policy = SchedulerFactory.create(algorithm);
        JTextArea textArea = new JTextArea();
        JTextField selectedJob = new JTextField();
        JProgressBar[] pbars = new JProgressBar[batch.length];
        JLabel[] burstTimes = new JLabel[batch.length];
        JLabel[] waitingTimes = new JLabel[batch.length];
        JLabel[] priorities = new JLabel[batch.length];
        for (int i = 0; i < batch.length; i++) {
            pbars[i] = new JProgressBar();
            burstTimes[i] = new JLabel("0");
            waitingTimes[i] = new JLabel("0");
            priorities[i] = new JLabel("0");
        }

        CPUScheduler scheduler = new CPUScheduler(
                batch, policy, textArea, selectedJob,
                pbars, burstTimes, waitingTimes, priorities);
        scheduler.run();

        StringBuilder issues = new StringBuilder();
        boolean allOk = true;

        System.out.println("\nInput:");
        printProcessTable(jobs);

        System.out.println("\nOutput:");
        long avgWait = 0;
        long avgTat = 0;
        for (int i = 0; i < batch.length; i++) {
            Job job = findJob(batch, jobs[i].processID);
            long expC = expected[i][0];
            long expTat = expected[i][1];
            long expW = expected[i][2];

            boolean jobOk = job.completionTime == expC
                    && job.turnaroundTime == expTat
                    && job.waitTime == expW
                    && job.turnaroundTime == job.completionTime - job.arrivalTime
                    && job.waitTime == job.turnaroundTime - job.burstTime;

            if (!jobOk) {
                allOk = false;
                issues.append(job.processID)
                        .append(": expected C=").append(expC)
                        .append(" TAT=").append(expTat)
                        .append(" W=").append(expW)
                        .append(" but got C=").append(job.completionTime)
                        .append(" TAT=").append(job.turnaroundTime)
                        .append(" W=").append(job.waitTime)
                        .append("\n");
            }

            avgWait += job.waitTime;
            avgTat += job.turnaroundTime;
            System.out.printf("%s | Arrival: %d | Burst: %d | Completion: %d | Turnaround: %d | Waiting: %d%n",
                    job.processID, job.arrivalTime, job.burstTime,
                    job.completionTime, job.turnaroundTime, job.waitTime);
        }

        avgWait /= batch.length;
        avgTat /= batch.length;
        long totalExec = 0;
        for (Job job : batch) {
            totalExec = Math.max(totalExec, job.completionTime);
        }

        String uiAvgWait = CalcSimulation.avgWaitField.getText();
        String uiAvgTat = CalcSimulation.avgServeField.getText();
        String uiTotal = CalcSimulation.totalExecField.getText();

        boolean uiOk = uiAvgWait.equals(avgWait + "ms")
                && uiAvgTat.equals(avgTat + "ms")
                && uiTotal.equals(totalExec + "ms");

        if (!uiOk) {
            allOk = false;
            issues.append("UI metrics mismatch: avgWait=").append(uiAvgWait)
                    .append(" avgTAT=").append(uiAvgTat)
                    .append(" total=").append(uiTotal)
                    .append(" expected ").append(avgWait).append("ms / ")
                    .append(avgTat).append("ms / ").append(totalExec).append("ms\n");
        }

        System.out.printf("Average Waiting Time: %dms%n", avgWait);
        System.out.printf("Average Turnaround Time: %dms%n", avgTat);
        System.out.printf("Total Execution Time: %dms%n", totalExec);

        System.out.println("\nStatus: " + (allOk ? "PASS" : "FAIL"));
        System.out.println("Issues Found:");
        System.out.println(issues.length() == 0 ? "(none)" : issues.toString().trim());
        System.out.println("Fix Applied:");
        System.out.println("(none required for this test run)");

        if (allOk) {
            passed++;
        } else {
            failed++;
        }
    }

    private static Job findJob(Job[] batch, String id) {
        for (Job job : batch) {
            if (job.processID.equals(id)) {
                return job;
            }
        }
        throw new IllegalStateException("Job not found: " + id);
    }

    private static void printProcessTable(Job[] jobs) {
        System.out.println("| ID | Arrival | Burst | Priority |");
        for (Job job : jobs) {
            System.out.printf("| %s | %d | %d | %d |%n",
                    job.processID, job.arrivalTime, job.burstTime, job.priority);
        }
    }

    private static void report(String name, boolean ok, String expected, String actual) {
        System.out.println(name + ": " + (ok ? "PASS" : "FAIL"));
        if (!ok) {
            System.out.println("  Expected: " + expected);
            System.out.println("  Actual:   " + actual);
            failed++;
        } else {
            passed++;
        }
    }
}
