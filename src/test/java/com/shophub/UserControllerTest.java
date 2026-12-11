package com.shophub;

import com.shophub.controller.UserController;
import com.shophub.entity.UserEntity;
import com.shophub.exception.ApiExceptionHandler;
import com.shophub.repository.UserRepository;
import com.shophub.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        UserRepository users = mock(UserRepository.class);
        UserEntity user = new UserEntity();
        user.setUsername("testuser");
        user.setPasswordHash("private");
        user.setRole("USER");
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(users.saveAndFlush(user)).thenReturn(user);
        mvc = MockMvcBuilders.standaloneSetup(new UserController(new UserService(users, new MockEnvironment(), 0)))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void readsAndUpdatesAuthenticatedProfileWithoutExposingPrivateFields() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").principal(() -> "missing")).andExpect(status().isNotFound());
        String profile = """
                {"firstName":"Linh","lastName":"Nguyen","email":"linh@example.com",
                "username":"testuser","phone":"0912345678","image":"https://example.com/avatar.jpg"}
                """;
        mvc.perform(put("/api/users/me").principal(() -> "testuser")
                        .contentType(MediaType.APPLICATION_JSON).content(profile))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.firstName").value("Linh"))
                .andExpect(jsonPath("$.data.image").value("https://example.com/avatar.jpg"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.data.role").doesNotExist());
        mvc.perform(put("/api/users/me").principal(() -> "testuser")
                        .contentType(MediaType.APPLICATION_JSON).content(profile.replace("linh@example.com", "invalid")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(1));
    }

    @Test
    void permitsAngularProfileRequest() throws Exception {
        mvc.perform(get("/api/users/me").header("Origin", "http://localhost:4200")
                        .principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }
}
