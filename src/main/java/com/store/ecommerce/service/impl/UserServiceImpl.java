package com.store.ecommerce.service.impl;

import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.UserRole;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.UserRepository;
import com.store.ecommerce.service.UserService;
import org.mindrot.jbcrypt.BCrypt;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private  final TransactionManager transactionManager;

    public UserServiceImpl(UserRepository userRepository, TransactionManager transactionManager){
        this.userRepository = userRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public UserDto login(String email, String password){
        return transactionManager.executeReadOnly(() ->{
            User user = userRepository.findByEmail(email);
            if(user != null){
                String hashedPass = user.getPasswordHash();
                if(BCrypt.checkpw(password, hashedPass)){
                    return toUserDto(user);
                }
            }
            return null;
        });
    }

    @Override
    public boolean isEmailTaken(String email){
        return transactionManager.executeReadOnly(() -> {
            User user = userRepository.findByEmail(email);
            if(user == null) return false;
            else return true;
        });
    }

    @Override
    public UserDto signup(String firstName, String lastName, String email, String pass, String address, String phone){
        User user = new User();
        transactionManager.execute(() -> {
            if(userRepository.findByEmail(email) != null) return;
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPasswordHash(BCrypt.hashpw(pass, BCrypt.gensalt()));
            user.setAddress(address);
            user.setPhone(phone);
            user.setRole(UserRole.CUSTOMER);
            userRepository.save(user);
        });
       if(user.getFirstName() == null) return null;
       return toUserDto(user);
    }

    public static UserDto toUserDto(User entity){
        UserDto dto = new UserDto(
                entity.getFirstName(),
                entity.getLastName(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getRole(),
                entity.getUserId()
        );

        return dto;
    }

}
