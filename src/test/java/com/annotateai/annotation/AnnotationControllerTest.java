package com.annotateai.annotation;

import com.annotateai.classifier.Category;
import com.annotateai.classifier.Suggestion;
import com.annotateai.item.Item;
import com.annotateai.item.ItemRepository;
import com.annotateai.user.User;
import com.annotateai.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AnnotationControllerTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ItemRepository items;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void setup() {
        if (!users.existsByUsername("reviewer")) {
            users.save(new User("reviewer", encoder.encode("password123")));
        }
    }

    private Long newItem(Category suggested) {
        User u = users.findByUsername("reviewer").orElseThrow();
        Item item = new Item("some text", u);
        item.applySuggestion(new Suggestion(suggested, 0.9));
        return items.save(item).getId();
    }

    private String url(Long id) { return "/api/items/" + id + "/annotation"; }

    @Test
    void acceptingSuggestionIsAgreed() throws Exception {
        Long id = newItem(Category.TRANSPORT);
        mvc.perform(post(url(id)).with(httpBasic("reviewer", "password123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"TRANSPORT\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.agreed").value(true));
    }

    @Test
    void correctingSuggestionIsNotAgreed() throws Exception {
        Long id = newItem(Category.TRANSPORT);
        mvc.perform(post(url(id)).with(httpBasic("reviewer", "password123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"DINING\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.agreed").value(false))
            .andExpect(jsonPath("$.aiLabel").value("TRANSPORT"))
            .andExpect(jsonPath("$.finalLabel").value("DINING"));
    }

    @Test
    void secondReviewReturns409() throws Exception {
        Long id = newItem(Category.OTHER);
        String body = "{\"label\":\"OTHER\"}";
        mvc.perform(post(url(id)).with(httpBasic("reviewer", "password123"))
            .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());
        mvc.perform(post(url(id)).with(httpBasic("reviewer", "password123"))
            .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isConflict());
    }

    @Test
    void unknownItemReturns404() throws Exception {
        mvc.perform(post(url(99999L)).with(httpBasic("reviewer", "password123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"OTHER\"}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void invalidLabelReturns400() throws Exception {
        Long id = newItem(Category.OTHER);
        mvc.perform(post(url(id)).with(httpBasic("reviewer", "password123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"FOOD\"}"))
            .andExpect(status().isBadRequest());
    }
}