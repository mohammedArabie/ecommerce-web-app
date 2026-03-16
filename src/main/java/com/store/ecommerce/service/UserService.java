package com.store.ecommerce.service;

import com.store.ecommerce.dto.UserDto;

public interface UserService {
    public UserDto login(String email, String password);

    public boolean isEmailTaken(String email);

    public UserDto signup(String firstName, String lastName, String email, String pass, String address, String phone);
}