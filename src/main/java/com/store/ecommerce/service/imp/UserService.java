package com.store.ecommerce.service.imp;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.Role;
import org.mindrot.jbcrypt.BCrypt;

public interface UserService {
    public User login(String email, String password);

    public boolean isEmailTaken(String email);

    public User signup(String firstName, String lastName, String email, String pass, String address, String phone);
}