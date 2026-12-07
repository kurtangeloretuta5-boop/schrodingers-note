package mistakenotebook.ds;

import mistakenotebook.model.Mistake;

/** Linked queue: first logged, first reviewed. */
public class ReviewQueue {
    private Node<Mistake> front, rear;
    private int size;

    public void enqueue(Mistake m) {
        Node<Mistake> n = new Node<>(m);
        if (rear == null) front = rear = n;
        else { rear.next = n; rear = n; }
        size++;
    }

    public Mistake dequeue() {
        if (front == null) return null;
        Mistake m = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return m;
    }

    public boolean isEmpty() { return front == null; }
    public int size() { return size; }
}
