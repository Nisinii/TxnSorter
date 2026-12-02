package com.annotateai.item;

import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springdoc.core.annotations.ParameterObject;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService service;

    public ItemController(ItemService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@Valid @RequestBody CreateItemRequest req,
                               Authentication auth) {
        return ItemResponse.from(service.create(req.text(), auth.getName()));
    }

    @GetMapping
    public Page<ItemResponse> list(@ParameterObject Pageable pageable) {
        return service.list(pageable).map(ItemResponse::from);
    }

    @GetMapping("/{id}")
    public ItemResponse get(@PathVariable Long id) {
        return ItemResponse.from(service.get(id));
    }
}