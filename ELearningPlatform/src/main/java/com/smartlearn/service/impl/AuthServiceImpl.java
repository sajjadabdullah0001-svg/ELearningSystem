package com.smartlearn.service.impl;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.smartlearn.dao.UserRepository;
import com.smartlearn.dao.impl.UserRepositoryImpl;
import com.smartlearn.exception.AuthenticationException;
import com.smartlearn.model.User;
import com.smartlearn.service.AuthService;

public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository = new UserRepositoryImpl();

    @Override
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), user.getPasswordHash());
        if (!result.verified) {
            throw new AuthenticationException("Invalid email or password");
        }
        return user;
    }
}
