public class PriorityPolicy implements Scheduler {
    private final MaxPriorityQueue ready = new MaxPriorityQueue();

    public PriorityPolicy() {}

    public boolean isEmpty() {
        return ready.isEmpty();
    }

    public void enqueue(Job job) {
        ready.insert(job);
    }

    public Job dequeue() {
        if (isEmpty()) {
            return null;
        }
        return ready.extractMax();
    }

    public void allocateCPU(Job job) {
        getRemainingProcesses();
    }

    public Node peek() {
        if (isEmpty()) {
            return null;
        }
        return new Node(ready.getMax());
    }

    public String getRemainingProcesses() {
        return ready.getProcessList();
    }
}
