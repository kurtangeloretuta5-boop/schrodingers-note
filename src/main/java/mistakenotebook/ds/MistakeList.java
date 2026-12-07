package mistakenotebook.ds;

import mistakenotebook.model.Mistake;
import java.util.Arrays;

/** Singly linked list that stores every logged mistake. */
public class MistakeList {
    private Node<Mistake> head, tail;
    private int size;

    public void add(Mistake m) {
        Node<Mistake> n = new Node<>(m);
        if (head == null) head = tail = n;
        else { tail.next = n; tail = n; }
        size++;
    }

    public boolean remove(Mistake m) {
        Node<Mistake> prev = null, cur = head;
        while (cur != null) {
            if (cur.data == m) {
                if (prev == null) head = cur.next;
                else prev.next = cur.next;
                if (cur == tail) tail = prev;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public Mistake[] toArray() {
        Mistake[] out = new Mistake[size];
        int i = 0;
        for (Node<Mistake> cur = head; cur != null; cur = cur.next) out[i++] = cur.data;
        return out;
    }

    /** Linear search over topic, question, and mistake reflection text. */
    public Mistake[] search(String key) {
        String k = key.toLowerCase();
        Mistake[] tmp = new Mistake[size];
        int n = 0;
        for (Node<Mistake> cur = head; cur != null; cur = cur.next) {
            Mistake m = cur.data;
            if (m.getTopic().toLowerCase().contains(k)
                || m.getQuestion().toLowerCase().contains(k)
                || m.getWhyWrong().toLowerCase().contains(k)) {
                tmp[n++] = m;
            }
        }
        return Arrays.copyOf(tmp, n);
    }

    public int size() { return size; }
}
