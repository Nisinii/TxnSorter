package com.annotateai.item;

import com.annotateai.user.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {
    private final ItemRepository items;
    private final UserRepository users;

    public ItemService(ItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
    }

    @Transactional
    public Item create(String text, String username) {
        User user = users.findByUsername(username).orElseThrow();
        return items.save(new Item(text.trim(), user));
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