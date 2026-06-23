public class FCFSPolicy implements Scheduler {
    Node head, tail;

    public FCFSPolicy() {
        head = tail = null;
    }

    public boolean isEmpty() { return head == null; }

    public void enqueue(Job job) {
        Node newNode = new Node(job);
        if(isEmpty()) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = tail.next;
        }
    }

    public Job dequeue() {
        if(isEmpty()) {
            return null;
        }
        Job tempJob = head.job;
        head = head.next;
        return tempJob;
    }

    public void allocateCPU(Job job) {
        getRemainingProcesses();
    }

    public void enqueueAtHead(Job job) {
        Node newNode = new Node(job);
        if(isEmpty()) head = newNode;
        else {
            Node temp = head;
            head = newNode;
            head.next = temp;
        }
    }

    public Node peek() {
        return head;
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
}
