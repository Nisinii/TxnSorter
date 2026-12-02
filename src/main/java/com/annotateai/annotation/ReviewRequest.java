package com.annotateai.annotation;

import com.annotateai.classifier.Category;
import jakarta.validation.constraints.NotNull;

public record ReviewRequest(@NotNull Category label) {}