package com.annotateai.stats;

import com.annotateai.user.User;
import com.annotateai.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
class StatsControllerTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void setup() {
        if (!users.existsByUsername("statsuser")) {
            users.save(new User("statsuser", encoder.encode("password123")));
        }
    }

    @Test
    void returnsStatsForLoggedInUser() throws Exception {
        mvc.perform(get("/api/stats").with(httpBasic("statsuser", "password123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.agreementRate").exists())
            .andExpect(jsonPath("$.mostCorrected").isArray());
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get("/api/stats"))
            .andExpect(status().isUnauthorized());
    }
}