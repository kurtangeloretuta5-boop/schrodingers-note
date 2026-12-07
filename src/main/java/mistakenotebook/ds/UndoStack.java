package mistakenotebook.ds;

import mistakenotebook.model.Mistake;
import java.util.Arrays;

/** Array-based stack: the last logged mistake is the first one undone. */
public class UndoStack {
    private Mistake[] items = new Mistake[16];
    private int top = 0;

    public void push(Mistake m) {
        if (top == items.length) items = Arrays.copyOf(items, items.length * 2);
        items[top++] = m;
    }

    public Mistake pop() {
        if (top == 0) return null;
        Mistake m = items[--top];
        items[top] = null;
        return m;
    }

    public boolean remove(Mistake target) {
        for (int i = 0; i < top; i++) {
            if (items[i] == target) {
                int remaining = top - i - 1;
                if (remaining > 0) System.arraycopy(items, i + 1, items, i, remaining);
                items[--top] = null;
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() { return top == 0; }
}
