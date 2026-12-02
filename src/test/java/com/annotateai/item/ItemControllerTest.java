package com.annotateai.item;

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
class ItemControllerTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void setup() {
        if (!users.existsByUsername("tester")) {
            users.save(new User("tester", encoder.encode("password123")));
        }
    }

    @Test
    void createsAndFetchesItem() throws Exception {
        mvc.perform(post("/api/items")
                .with(httpBasic("tester", "password123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"UBER TRIP 12.50 SEK\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.text").value("UBER TRIP 12.50 SEK"))
            .andExpect(jsonPath("$.suggestedLabel").value("TRANSPORT"));

        mvc.perform(get("/api/items").with(httpBasic("tester", "password123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isNotEmpty());
    }

    @Test
    void rejectsBlankText() throws Exception {
        mvc.perform(post("/api/items")
                .with(httpBasic("tester", "password123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"   \"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void unknownItemReturns404() throws Exception {
        mvc.perform(get("/api/items/99999").with(httpBasic("tester", "password123")))
            .andExpect(status().isNotFound());
    }
}