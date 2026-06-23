/**
 * Ready queue for non-preemptive SJF.
 * Dequeues the job with the smallest initial burst time.
 */
public class SJFPolicy implements Scheduler {
    private Job[] ready = new Job[10];
    private int count = 0;

    public boolean isEmpty() {
        return count == 0;
    }

    public void enqueue(Job job) {
        if (count == ready.length) {
            Job[] expanded = new Job[ready.length * 2];
            System.arraycopy(ready, 0, expanded, 0, count);
            ready = expanded;
        }
        ready[count++] = job;
    }

    public Job dequeue() {
        if (isEmpty()) {
            return null;
        }
        return removeBest(false);
    }

    public Node peek() {
        if (isEmpty()) {
            return null;
        }
        Job best = findBest(false);
        return new Node(best);
    }

    public String getRemainingProcesses() {
        StringBuilder rem = new StringBuilder();
        for (int i = 0; i < count; i++) {
            rem.append(ready[i].processID).append(' ');
        }
        return rem.toString().trim();
    }

    public void allocateCPU(Job job) {
        getRemainingProcesses();
    }

    private Job findBest(boolean useRemaining) {
        int best = 0;
        for (int i = 1; i < count; i++) {
            if (isPreferred(ready[i], ready[best], useRemaining)) {
                best = i;
            }
        }
        return ready[best];
    }

    private Job removeBest(boolean useRemaining) {
        int best = 0;
        for (int i = 1; i < count; i++) {
            if (isPreferred(ready[i], ready[best], useRemaining)) {
                best = i;
            }
        }
        Job selected = ready[best];
        for (int i = best; i < count - 1; i++) {
            ready[i] = ready[i + 1];
        }
        count--;
        return selected;
    }

    private boolean isPreferred(Job candidate, Job current, boolean useRemaining) {
        int candidateBurst = useRemaining ? candidate.lastRemainingBurst : (int) candidate.burstTime;
        int currentBurst = useRemaining ? current.lastRemainingBurst : (int) current.burstTime;
        if (candidateBurst != currentBurst) {
            return candidateBurst < currentBurst;
        }
        if (candidate.arrivalTime != current.arrivalTime) {
            return candidate.arrivalTime < current.arrivalTime;
        }
        return candidate.processID.compareTo(current.processID) < 0;
    }
}
