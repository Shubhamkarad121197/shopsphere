package com.shopsphere.shopsphere.service.impl;


import com.shopsphere.shopsphere.user.RegisterRequestDTO;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import com.shopsphere.shopsphere.user.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();

    public UserServiceImpl(UserRepository userRepository){
        this.userRepository=userRepository;
    }
    @Override
    public String registerUser(RegisterRequestDTO registerRequestDTO) {
        if(userRepository.existsByEmail(registerRequestDTO.getEmail())){
            throw new RuntimeException("Email is already exists");
        }
        User user=new User();
        user.setName(registerRequestDTO.getName());
        user.setEmail(registerRequestDTO.getEmail());

        user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));

        user.setRole("CUSTOMER");

        user.setCreatAtTime(LocalDateTime.now());

        userRepository.save(user);

        return "User Registered Successfully";
    }
}
