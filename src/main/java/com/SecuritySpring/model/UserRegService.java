package com.SecuritySpring.model;

import com.SecuritySpring.dto.ApiResponse;
import com.SecuritySpring.dto.UserRegDto;
import com.SecuritySpring.entity.User;
import com.SecuritySpring.repositories.UserRepo;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserRegService {

    private UserRepo userRepo;
    private PasswordEncoder passwordEncoder;

    public UserRegService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }


    public ApiResponse<String> register( UserRegDto userDto) {
        // if exists don't register
        if (userRepo.existsByEmail(userDto.getEmail()) || userRepo.existsByMobile(userDto.getMobile())) {
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("Failed Registration!!! Duplicate Entry!!!");
            response.setCode(300);
            response.setData("Mobile or Email already exists!!! ");
            return response;
            //  if user not exists then Register
        } else {
            User user = new User();
            BeanUtils.copyProperties(userDto, user);
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            userRepo.save(user);
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("Register successful");
            response.setCode(201);
            response.setData("Congratulations!! Welcome to Spring Security !!!");
            return response;
        }
    }
}
