package com.annotateai.classifier;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RuleBasedClassifierTest {

    private final Classifier classifier = new RuleBasedClassifier();

    @Test
    void classifiesTransport() {
        Suggestion s = classifier.classify("UBER TRIP 12.50 SEK");
        assertEquals(Category.TRANSPORT, s.label());
        assertEquals(0.9, s.confidence());
    }

    @Test
    void classifiesSubscription() {
        assertEquals(Category.SUBSCRIPTIONS, classifier.classify("Netflix monthly").label());
    }

    @Test
    void matchesWholeWordsOnly() {
        assertEquals(Category.OTHER, classifier.classify("Slack workspace").label());
    }

    @Test
    void unknownTextFallsBackToOtherWithLowConfidence() {
        Suggestion s = classifier.classify("random text");
        assertEquals(Category.OTHER, s.label());
        assertEquals(0.3, s.confidence());
    }
}