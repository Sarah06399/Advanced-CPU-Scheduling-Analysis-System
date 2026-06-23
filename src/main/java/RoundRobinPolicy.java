public class RoundRobinPolicy implements Scheduler {
    static final long TIME_QUANTUM = 140;

    Node head = null;
    Node tail = null;

    public RoundRobinPolicy() {}

    public void enqueue(Job job) {
        Node newNode = new Node(job);
        if(isEmpty()) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = tail.next;
        }
    }

    public void allocateCPU(Job job) {
        getRemainingProcesses();
    }

    public Job dequeue() {
        if(isEmpty()) {
            return null;
        }
        Job tempJob = head.job;
        head = head.next;
        return tempJob;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public String getRemainingProcesses() {
        Node trav = head;
        String rem = new String();
        if(isEmpty()) return "";
        while(trav != null) {
            rem += trav.job.processID + " ";
            trav = trav.next;
        }
        return rem;
    }

    public Node peek() {
        return head;
    }
}
