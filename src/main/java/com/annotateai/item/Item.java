package com.annotateai.item;

import com.annotateai.classifier.Suggestion;
import com.annotateai.user.User;
import com.annotateai.classifier.Category;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "items")
public class Item {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String text;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Enumerated(EnumType.STRING)
    private Category suggestedLabel;

    private Double confidence;

    protected Item() {}

    public Item(String text, User createdBy) {
        this.text = text;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }

    public String getText() { return text; }

    public Instant getCreatedAt() { return createdAt; }

    public void applySuggestion(Suggestion s) {
        this.suggestedLabel = s.label();
        this.confidence = s.confidence();
    }

    public Category getSuggestedLabel() { return suggestedLabel; }

    public Double getConfidence() { return confidence; }
}