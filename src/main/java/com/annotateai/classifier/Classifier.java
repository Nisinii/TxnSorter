package com.annotateai.classifier;

public interface Classifier {
    Suggestion classify(String text);
}