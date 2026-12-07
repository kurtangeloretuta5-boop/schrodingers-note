package mistakenotebook.algo;

import mistakenotebook.model.Mistake;

/** Counts mistakes per topic, then orders topics weakest-first with selection sort. */
public final class TopicRanker {
    private TopicRanker() {}

    public record TopicCount(String topic, int count) {}

    public static TopicCount[] rank(Mistake[] items) {
        String[] names = new String[items.length];
        int[] counts = new int[items.length];
        int n = 0;

        for (Mistake m : items) {
            int idx = -1;
            for (int i = 0; i < n; i++) {
                if (names[i].equalsIgnoreCase(m.getTopic())) { idx = i; break; }
            }
            if (idx == -1) { names[n] = m.getTopic(); idx = n++; }
            counts[idx] += 1 + m.getMissed();   // missed reviews make a topic weaker
        }

        // selection sort, largest count first
        for (int i = 0; i < n - 1; i++) {
            int max = i;
            for (int j = i + 1; j < n; j++) {
                if (counts[j] > counts[max]) max = j;
            }
            int c = counts[i]; counts[i] = counts[max]; counts[max] = c;
            String s = names[i]; names[i] = names[max]; names[max] = s;
        }

        TopicCount[] out = new TopicCount[n];
        for (int i = 0; i < n; i++) out[i] = new TopicCount(names[i], counts[i]);
        return out;
    }
}
