package com.annotateai.stats;

import com.annotateai.annotation.AnnotationRepository;
import com.annotateai.annotation.LabelCount;
import com.annotateai.classifier.Category;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatsServiceTest {

    private final AnnotationRepository repo = mock(AnnotationRepository.class);
    private final StatsService service = new StatsService(repo);

    @Test
    void noReviewsGivesZeroRateAndEmptyList() {
        when(repo.countByAiLabel()).thenReturn(List.of());

        StatsResponse r = service.compute();

        assertEquals(0, r.totalReviewed());
        assertEquals(0.0, r.agreementRate());
        assertTrue(r.mostCorrected().isEmpty());
    }

    @Test
    void computesAgreementRateAndRanksCorrectedLabels() {
        when(repo.countByAiLabel()).thenReturn(List.of(
            new LabelCount(Category.TRANSPORT, 4L, 1L),
            new LabelCount(Category.DINING, 3L, 2L),
            new LabelCount(Category.OTHER, 3L, 0L)));

        StatsResponse r = service.compute();

        assertEquals(10, r.totalReviewed());
        assertEquals(7, r.agreed());
        assertEquals(3, r.corrected());
        assertEquals(0.7, r.agreementRate());
        assertEquals(2, r.mostCorrected().size());
        assertEquals(Category.DINING, r.mostCorrected().get(0).label());
        assertEquals(0.6667, r.mostCorrected().get(0).correctionRate());
    }
}