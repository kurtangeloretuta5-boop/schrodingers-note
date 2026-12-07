package mistakenotebook.algo;

import java.util.Arrays;
import java.util.Optional;
import mistakenotebook.model.Mistake;

/** Recommends the open topic with the greatest weighted review difficulty. */
public final class StudyCoach {
    private StudyCoach() {}

    public record Suggestion(String topic, int openMistakes, int missedReviews) {}

    public static Optional<Suggestion> recommend(Mistake[] items) {
        Mistake[] open = Arrays.stream(items)
            .filter(mistake -> !mistake.isFixed())
            .toArray(Mistake[]::new);
        TopicRanker.TopicCount[] ranked = TopicRanker.rank(open);
        if (ranked.length == 0) return Optional.empty();

        String topic = ranked[0].topic();
        int openMistakes = 0;
        int missedReviews = 0;
        for (Mistake mistake : open) {
            if (mistake.getTopic().equalsIgnoreCase(topic)) {
                openMistakes++;
                missedReviews += mistake.getMissed();
            }
        }
        return Optional.of(new Suggestion(topic, openMistakes, missedReviews));
    }
}
