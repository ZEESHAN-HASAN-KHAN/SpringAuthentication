package com.example.auth.service;

import com.example.auth.entity.User;
import com.example.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public User findUser(String username){
       return userRepository.findByUserName(username).orElse(null);
    }


    public User saveUser(User user){
        return userRepository.save(user);
    }
}
