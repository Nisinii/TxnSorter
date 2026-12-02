package com.annotateai.item;

import com.annotateai.classifier.Classifier;
import com.annotateai.user.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {
    private final ItemRepository items;
    private final UserRepository users;
    private final Classifier classifier;

    public ItemService(ItemRepository items, UserRepository users, Classifier classifier) {
        this.items = items;
        this.users = users;
        this.classifier = classifier;
    }

    @Transactional
    public Item create(String text, String username) {
        User user = users.findByUsername(username).orElseThrow();
        Item item = new Item(text.trim(), user);
        item.applySuggestion(classifier.classify(item.getText()));
        return items.save(item);
    }

    @Transactional(readOnly = true)
    public Page<Item> list(Pageable pageable) {
        return items.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Item get(Long id) {
        return items.findById(id).orElseThrow(() -> new ItemNotFoundException(id));
    }
}