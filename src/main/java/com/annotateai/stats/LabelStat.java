package com.annotateai.stats;

import com.annotateai.classifier.Category;

public record LabelStat(Category label, long reviewed, long corrections,
                        double correctionRate) {}