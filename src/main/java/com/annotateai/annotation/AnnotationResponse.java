package com.annotateai.annotation;

import com.annotateai.classifier.Category;
import java.time.Instant;

public record AnnotationResponse(Long itemId, Category aiLabel, Category finalLabel,
                                 boolean agreed, Instant createdAt) {
    public static AnnotationResponse from(Annotation a) {
        return new AnnotationResponse(a.getItem().getId(), a.getAiLabel(),
                a.getFinalLabel(), a.isAgreed(), a.getCreatedAt());
    }
}