package com.annotateai.annotation;

import com.annotateai.classifier.Category;
import com.annotateai.item.Item;
import com.annotateai.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "annotations",
       uniqueConstraints = @UniqueConstraint(columnNames = "item_id"))
public class Annotation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "annotator_id")
    private User annotator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category aiLabel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category finalLabel;

    @Column(nullable = false)
    private boolean agreed;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Annotation() {}

    public Annotation(Item item, User annotator, Category aiLabel, Category finalLabel) {
        this.item = item;
        this.annotator = annotator;
        this.aiLabel = aiLabel;
        this.finalLabel = finalLabel;
        this.agreed = aiLabel == finalLabel;
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public Category getAiLabel() { return aiLabel; }
    public Category getFinalLabel() { return finalLabel; }
    public boolean isAgreed() { return agreed; }
    public Instant getCreatedAt() { return createdAt; }
}