package com.annotateai.stats;

import java.util.List;

public record StatsResponse(long totalReviewed, long agreed, long corrected,
                            double agreementRate, List<LabelStat> mostCorrected) {}