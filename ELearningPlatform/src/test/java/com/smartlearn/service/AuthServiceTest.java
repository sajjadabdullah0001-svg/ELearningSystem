package com.smartlearn.service;

import com.smartlearn.exception.AuthenticationException;
import com.smartlearn.model.User;
import com.smartlearn.service.impl.AuthServiceImpl;
import com.smartlearn.util.DatabaseInitializer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private static final AuthService authService = new AuthServiceImpl();

    @BeforeAll
    static void setup() {
        DatabaseInitializer.initialize();
    }

    @Test
    void loginShouldWorkForSeededAdmin() {
        User user = authService.login("admin@gmail.com", "123456");
        Assertions.assertEquals("Admin Dashboard", user.dashboardTitle());
    }

    @Test
    void loginShouldFailForWrongPassword() {
        Assertions.assertThrows(AuthenticationException.class,
                () -> authService.login("admin@gmail.com", "wrong"));
    }
}
