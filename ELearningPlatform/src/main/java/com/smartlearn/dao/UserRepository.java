package com.smartlearn.dao;

import com.smartlearn.model.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByEmail(String email);
}
