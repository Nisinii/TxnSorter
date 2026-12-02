package com.annotateai.classifier;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class RuleBasedClassifier implements Classifier {

    private record Rule(Category category, Set<String> keywords) {}

    private static final List<Rule> RULES = List.of(
        new Rule(Category.TRANSPORT,
            Set.of("uber", "bolt", "taxi", "sl", "vasttrafik", "sj", "train", "bus")),
        new Rule(Category.SUBSCRIPTIONS,
            Set.of("netflix", "spotify", "subscription", "hbo", "disney")),
        new Rule(Category.GROCERIES,
            Set.of("ica", "coop", "willys", "lidl", "hemkop", "grocery", "supermarket")),
        new Rule(Category.DINING,
            Set.of("restaurant", "cafe", "pizza", "sushi", "burger", "mcdonald", "starbucks"))
    );

    private static final double MATCH_CONFIDENCE = 0.9;
    private static final double FALLBACK_CONFIDENCE = 0.3;

    @Override
    public Suggestion classify(String text) {
        Set<String> words = tokenize(text);
        for (Rule rule : RULES) {
            for (String keyword : rule.keywords()) {
                if (words.contains(keyword)) {
                    return new Suggestion(rule.category(), MATCH_CONFIDENCE);
                }
            }
        }
        return new Suggestion(Category.OTHER, FALLBACK_CONFIDENCE);
    }

    private Set<String> tokenize(String text) {
        Set<String> words = new HashSet<>();
        for (String w : text.toLowerCase().split("[^\\p{L}]+")) {
            if (!w.isBlank()) words.add(w);
        }
        return words;
    }
}