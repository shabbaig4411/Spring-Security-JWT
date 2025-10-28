package com.SecuritySpring.controller;

import com.SecuritySpring.dto.ApiResponse;
import com.SecuritySpring.dto.LoginDto;
import com.SecuritySpring.dto.UserRegDto;
import com.SecuritySpring.entity.User;
import com.SecuritySpring.exception.InvalidPasswordException;
import com.SecuritySpring.model.JwtService;
import com.SecuritySpring.model.UserRegService;
import com.SecuritySpring.repositories.UserRepo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private UserRegService userRegService;
    private UserRepo userRepo;
    private AuthenticationManager authenticationManager;
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserController(UserRegService userRegService, UserRepo userRepo, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRegService = userRegService;
        this.userRepo = userRepo;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // http://localhost:8080/api/v1/register
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@RequestBody @Valid UserRegDto userDto, BindingResult bindingResult) {

        //  validation
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .toList();

            ApiResponse<List<String>> response = new ApiResponse<>();
            response.setMessage("Validation Failed!");
            response.setCode(400);
            response.setData(errors);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } else {

            ApiResponse<String> response = userRegService.register(userDto);
            return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
            // return ResponseEntity.status(response.getCode()).body(response);
        }
    }


    //  login by Mobile And Password
    // http://localhost:8080/api/v1/login

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> loginCheck(@RequestBody @Valid LoginDto loginDto, BindingResult bindingResult) {

        //  validation
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .toList();

            ApiResponse<List<String>> response = new ApiResponse<>();
            response.setMessage("Validation Failed!");
            response.setCode(400);
            response.setData(errors);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        boolean result = userRepo.existsByMobile(loginDto.getMobile());
        if (result) {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(loginDto.getMobile(), loginDto.getPassword());
            try {
                Authentication authentication = authenticationManager.authenticate(token);

                /**     //  The Manual Way to Understand How Internally authentication is happening here!
                 User user = userRepo.findByMobile(loginDto.getMobile());
                 // loginDto.getPassword() -> entered password to login.
                 // user.getPassword() -> got password from DB to match.
                 if (passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                 //  passwordEncoder matches(rawPassword and encryptedPassword)
                 System.out.print("Logged In successfully.  Password Matched!");
                 }
                 */

                if (authentication.isAuthenticated()) {
                    //  Generate Token
                    String jwtToken = jwtService.generateToken(loginDto.getMobile());

// Create an internal HTTP call to /user/home-(BAD CONVENTION) need to be handle @ client for Rest Api's
//                    RestTemplate restTemplate = new RestTemplate();
//                    HttpHeaders headers = new HttpHeaders();
//                    headers.set("Authorization", "Bearer " + jwtToken);
//                    HttpEntity<String> entity = new HttpEntity<>(headers);
//
//                    ResponseEntity<String> homeResponse = restTemplate.exchange(
//                            "http://localhost:8080/api/v1/user/home",
//                            HttpMethod.POST,
//                            entity,
//                            String.class
//                    );

                    //  returning back Jwt Token to Client to handle manually
                    ApiResponse response = new ApiResponse<>();
                    response.setMessage("Logged in successfully!");
                    response.setCode(200);
                    response.setData("Token: " + jwtToken);
                    return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
                }
            } catch (BadCredentialsException e) {
                throw new InvalidPasswordException("Invalid Password!!!!");
            } catch (AuthenticationException e) {
                throw new InvalidPasswordException("Invalid Password!!!!");
            }
        }
        ApiResponse response = new ApiResponse<>();
        response.setMessage("Not Registered");
        response.setCode(404);
        response.setData("User not found");
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getCode()));
    }


    // http://localhost:8080/api/v1/admin/home
    @PostMapping("/admin/home")
    public ResponseEntity<ApiResponse<?>> admin() {

        ApiResponse res = new ApiResponse();
        res.setMessage("Hello Admin \n Welcome to ADMIN Home page!!!");
        res.setCode(200);
        res.setData("ADMIN home page!   This is THE ADMIN  HOME");
        return new ResponseEntity<>(res, HttpStatusCode.valueOf(res.getCode()));
    }

    // http://localhost:8080/api/v1/user/home
    @PostMapping("/user/home")
    public ResponseEntity<ApiResponse<?>> home() {

        ApiResponse res = new ApiResponse();
        res.setMessage("Hello User \n Welcome to USER Home page!!!");
        res.setCode(200);
        res.setData("User home page!   This is THE   HOME");
        return new ResponseEntity<>(res, HttpStatusCode.valueOf(res.getCode()));
    }

}
