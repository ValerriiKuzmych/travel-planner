package io.github.valeriikuzmych.travelplanner.controller.api;


import io.github.valeriikuzmych.travelplanner.repository.UserRepository;
import io.github.valeriikuzmych.travelplanner.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserService userService;


    @Test
    void registerUser_success() throws Exception {

        mockMvc.perform(post("/auth/registration").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "t3@t.com",
                                  "password": "password123",
                                  "confirmPassword": "password123"
                                }
                                """))
                .andExpect(status().isCreated());

        assertTrue(userRepository.existsByEmail("t3@t.com"));
    }

    @Test
    void registerUser_duplicateEmail_returns4xx() throws Exception {

        userService.registerUser("dup@t.com", "pass");

        mockMvc.perform(post("/auth/registration").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dup@t.com",
                                  "password": "password123",
                                  "confirmPassword": "password123"
                                }
                                """))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void loginUser_success() throws Exception {

        userService.registerUser("t2@t.com", "pass");

        mockMvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "t2@t.com",
                                  "password": "pass"
                                }
                                """))
                .andExpect(status().isOk());
    }


    @Test
    void loginUser_invalidPassword_returnsUnauthorized() throws Exception {

        userService.registerUser("bad@t.com", "pass");

        mockMvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "bad@t.com",
                                  "password": "wrong"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginUser_unknownEmail_returnsUnauthorized() throws Exception {

        mockMvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "no@user.com",
                                  "password": "pass"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void registerUser_invalidEmail_returns400() throws Exception {

        mockMvc.perform(post("/auth/registration").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "not-an-email",
                                  "password": "password123",
                                  "confirmPassword": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
