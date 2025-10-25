package com.telegram.tgcoffee.service.interfaces;

import com.telegram.tgcoffee.entity.User;

import java.util.List;
import java.util.function.Consumer;

public interface UserService {
    User getUserByUserId(Long userId);
    List<User> getAllUsers();
    void updateUser(Long userId, Consumer<User> mutator);

}
