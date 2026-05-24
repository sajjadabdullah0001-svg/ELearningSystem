package com.smartlearn.service;

import com.smartlearn.model.User;

public interface AuthService {
    User login(String email, String password);
}
