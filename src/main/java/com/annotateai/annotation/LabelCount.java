package com.annotateai.annotation;

import com.annotateai.classifier.Category;

public record LabelCount(Category label, Long reviewed, Long corrected) {}