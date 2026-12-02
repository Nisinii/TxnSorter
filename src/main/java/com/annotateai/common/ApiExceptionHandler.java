package com.annotateai.common;

import com.annotateai.annotation.AlreadyReviewedException;
import com.annotateai.auth.UsernameTakenException;
import com.annotateai.item.ItemNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(UsernameTakenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> taken(UsernameTakenException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(ItemNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(ItemNotFoundException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> invalid(MethodArgumentNotValidException e) {
        Map<String, String> fields = new HashMap<>();
        e.getBindingResult().getFieldErrors()
            .forEach(f -> fields.put(f.getField(), f.getDefaultMessage()));
        return Map.of("errors", fields);
    }

    @ExceptionHandler(AlreadyReviewedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> alreadyReviewed(AlreadyReviewedException e) {
        return Map.of("error", e.getMessage());
    }
}