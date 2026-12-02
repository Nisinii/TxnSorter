package com.annotateai.annotation;

import com.annotateai.classifier.Category;
import com.annotateai.item.Item;
import com.annotateai.item.ItemService;
import com.annotateai.user.User;
import com.annotateai.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnnotationService {
    private final AnnotationRepository annotations;
    private final ItemService itemService;
    private final UserRepository users;

    public AnnotationService(AnnotationRepository annotations,
                             ItemService itemService, UserRepository users) {
        this.annotations = annotations;
        this.itemService = itemService;
        this.users = users;
    }

    @Transactional
    public Annotation review(Long itemId, Category label, String username) {
        Item item = itemService.get(itemId);
        if (annotations.existsByItemId(itemId)) {
            throw new AlreadyReviewedException(itemId);
        }
        User annotator = users.findByUsername(username).orElseThrow();
        return annotations.save(
            new Annotation(item, annotator, item.getSuggestedLabel(), label));
    }
}