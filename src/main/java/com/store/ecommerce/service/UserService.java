package com.store.ecommerce.service;

import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.enums.UserRole;

import java.util.List;

public interface UserService {
    public UserDto login(String email, String password);

    public boolean isEmailTaken(String email);

    public UserDto signup(String firstName, String lastName, String email, String pass, String address, String phone);

    List<UserDto> getAllUsers();

    UserDto getUserById(Integer id);

    UserDto updateProfile(Integer userId, String firstName, String lastName,
                          String phone, String address);

    boolean changePassword(Integer userId, String oldPassword, String newPassword);

    void updateUserRole(int userId, UserRole newRole);
}