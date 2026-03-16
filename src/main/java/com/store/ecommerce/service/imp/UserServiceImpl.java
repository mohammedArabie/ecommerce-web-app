package com.store.ecommerce.service.imp;

import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.User;
import com.store.ecommerce.entity.enums.Role;
import com.store.ecommerce.mapper.UserToUserDto;
import com.store.ecommerce.persistence.transaction.TransactionManager;
import com.store.ecommerce.repository.UsersRepository;
import com.store.ecommerce.service.UserService;
import org.mindrot.jbcrypt.BCrypt;

public class UserServiceImpl implements UserService {
    private final UsersRepository usersRepository;
    private  final TransactionManager transactionManager;

    public UserServiceImpl(UsersRepository usersRepository, TransactionManager transactionManager){
        this.usersRepository = usersRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    public UserDto login(String email, String password){
        return transactionManager.executeReadOnly(() ->{
            User user = usersRepository.findByEmail(email);
            if(user != null){
                String hashedPass = user.getPasswordHash();
                if(BCrypt.checkpw(password, hashedPass)){
                    return UserToUserDto.toUserDto(user);
                }
            }
            return null;
        });
    }

    @Override
    public boolean isEmailTaken(String email){
        return transactionManager.executeReadOnly(() -> {
            User user = usersRepository.findByEmail(email);
            if(user == null) return false;
            else return true;
        });
    }

    @Override
    public UserDto signup(String firstName, String lastName, String email, String pass, String address, String phone){
        User user = new User();
        transactionManager.execute(() -> {
            if(usersRepository.findByEmail(email) != null) return;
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
       return UserToUserDto.toUserDto(user);
    }

}
