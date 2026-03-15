package com.store.ecommerce.service;

import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.Role;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.UsersRepository;
import org.mindrot.jbcrypt.BCrypt;

public class UserService {
    private final UsersRepository usersRepository;
    private  final TransactionManager transactionManager;

    public UserService(UsersRepository usersRepository, TransactionManager transactionManager){
        this.usersRepository = usersRepository;
        this.transactionManager = transactionManager;
    }

    public User login(String email, String password){
        return transactionManager.executeReadOnly(() ->{
            User user = usersRepository.findByEmail(email);
            if(user != null){
                String hashedPass = user.getPasswordHash();
                if(BCrypt.checkpw(password, hashedPass)){
                    return user;
                }
            }
            return null;
        });
    }

    public boolean isEmailTaken(String email){
        return transactionManager.executeReadOnly(() -> {
            User user = usersRepository.findByEmail(email);
            if(user == null) return false;
            else return true;
        });
    }

    public User signup(String fullName, String email, String pass, String address, String phone){
        User user = new User();
        transactionManager.execute(() -> {
            if(usersRepository.findByEmail(email) != null) return;
            String[] parts = fullName.trim().split("\\s+", 2);
            String firstName = parts[0];
            String lastName  = parts.length > 1 ? parts[1] : "";
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPasswordHash(BCrypt.hashpw(pass, BCrypt.gensalt()));
            user.setAddress(address);
            user.setPhone(phone);
            user.setRole(Role.CUSTOMER);
            usersRepository.save(user);
        });
       if(user.getFirstName() == null) return null;
       return user;
    }

}
