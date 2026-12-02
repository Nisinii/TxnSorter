package com.annotateai.stats;

import com.annotateai.annotation.AnnotationRepository;
import com.annotateai.annotation.LabelCount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;

@Service
public class StatsService {
    private static final int TOP_N = 5;

    private final AnnotationRepository annotations;

    public StatsService(AnnotationRepository annotations) {
        this.annotations = annotations;
    }

    @Transactional(readOnly = true)
    public StatsResponse compute() {
        List<LabelCount> rows = annotations.countByAiLabel();

        long total = rows.stream().mapToLong(LabelCount::reviewed).sum();
        long corrected = rows.stream().mapToLong(LabelCount::corrected).sum();

        List<LabelStat> mostCorrected = rows.stream()
            .filter(r -> r.corrected() > 0)
            .map(r -> new LabelStat(r.label(), r.reviewed(), r.corrected(),
                                    rate(r.corrected(), r.reviewed())))
            .sorted(Comparator.comparingLong(LabelStat::corrections).reversed()
                    .thenComparing(s -> s.label().name()))
            .limit(TOP_N)
            .toList();

        return new StatsResponse(total, total - corrected, corrected,
                                 rate(total - corrected, total), mostCorrected);
    }

    private double rate(long part, long whole) {
        if (whole == 0) return 0.0;
        return Math.round((double) part / whole * 10_000) / 10_000.0;
    }
}