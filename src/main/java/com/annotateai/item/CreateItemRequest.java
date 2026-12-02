package com.annotateai.item;

import jakarta.validation.constraints.*;

public record CreateItemRequest(@NotBlank @Size(max = 500) String text) {}