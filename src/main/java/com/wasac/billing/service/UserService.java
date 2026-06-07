package com.wasac.billing.service;

import com.wasac.billing.dto.AdminCreateUserRequest;
import com.wasac.billing.dto.UpdateUserRequest;
import com.wasac.billing.dto.UserDto;

import java.util.List;

public interface UserService {
    UserDto getUserById(Long id);
    List<UserDto> getAllUsers();
    UserDto createUser(AdminCreateUserRequest request);
    UserDto updateUser(Long id, UpdateUserRequest request);
    UserDto setActive(Long id, boolean active);
    void deleteUser(Long id);
}
