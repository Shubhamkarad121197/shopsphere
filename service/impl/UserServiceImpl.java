package com.shopsphere.shopsphere.service.impl;


import com.shopsphere.shopsphere.dto.AuthResponseDTO;
import com.shopsphere.shopsphere.dto.LoginRequestDTO;
import com.shopsphere.shopsphere.security.JwtService;
import com.shopsphere.shopsphere.user.RegisterRequestDTO;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import com.shopsphere.shopsphere.user.UserService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoderNew;

    public UserServiceImpl(UserRepository userRepository ,JwtService jwtService,PasswordEncoder passwordEncoderNew){
        this.userRepository=userRepository;
        this.jwtService=jwtService;
        this.passwordEncoderNew=passwordEncoderNew;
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

    @Override
    public AuthResponseDTO loginUser(LoginRequestDTO requestDTO){
        User user=userRepository.findByEmail(requestDTO.getEmail())
                .orElseThrow(()->
                        new BadCredentialsException("Invalid Email Id or Password"));

                    if(!passwordEncoderNew.matches(requestDTO.getPassword(), user.getPassword())){
                        throw new BadCredentialsException("Invalid email or password");
                    }
                    String token=jwtService.generateToken(user.getEmail());

                    AuthResponseDTO response=new AuthResponseDTO();

                    response.setAccessToken(token);
                    response.setTokenType("Bearer");
                    response.setUserId(user.getId());
                    response.setName(user.getName());
                    response.setEmail(user.getEmail());
                    response.setRole(user.getRole());

                    return response;


    }
}
