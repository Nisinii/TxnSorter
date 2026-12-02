package com.annotateai.annotation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface AnnotationRepository extends JpaRepository<Annotation, Long> {
    boolean existsByItemId(Long itemId);

    @Query("""
        select new com.annotateai.annotation.LabelCount(
            a.aiLabel,
            count(a),
            sum(case when a.agreed = false then 1 else 0 end))
        from Annotation a
        group by a.aiLabel
        """)
    List<LabelCount> countByAiLabel();
}