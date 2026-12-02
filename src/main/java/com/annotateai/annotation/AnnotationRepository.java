package com.annotateai.annotation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnotationRepository extends JpaRepository<Annotation, Long> {
    boolean existsByItemId(Long itemId);
}