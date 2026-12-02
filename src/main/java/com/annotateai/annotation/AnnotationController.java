package com.annotateai.annotation;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items/{itemId}/annotation")
public class AnnotationController {
    private final AnnotationService service;

    public AnnotationController(AnnotationService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnnotationResponse review(@PathVariable Long itemId,
                                     @Valid @RequestBody ReviewRequest req,
                                     Authentication auth) {
        return AnnotationResponse.from(service.review(itemId, req.label(), auth.getName()));
    }
}