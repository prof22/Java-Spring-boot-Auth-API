package com.emmanuel.authenicationapi.services;

import com.emmanuel.authenicationapi.dto.LoginRequestBody;
import com.emmanuel.authenicationapi.entities.User;
import com.emmanuel.authenicationapi.repository.UserRepository;
import com.emmanuel.authenicationapi.utils.ApiUtils;
import com.emmanuel.authenicationapi.utils.JwtUtils;
import com.emmanuel.authenicationapi.utils.ResponseBody;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    final UserRepository userRepository;
    final EmailService emailService;
    public UserService(UserRepository userRepository, EmailService emailService){
        this.userRepository = userRepository;
        this.emailService =  emailService;
    }


    public Object registerUser(User body){
        body.setVerified(false);
        //Check user email already exist. if yes return error
        if(userRepository.findByEmail(body.getEmail()).isPresent()){
            ResponseBody responseBody = new ResponseBody(400, false, "Email already exist", null);
            return ApiUtils.apiRespose(responseBody);
        }
        // hash password
        String hashPassword = passwordEncoder.encode(body.getPassword());
        body.setPassword(hashPassword);

        //Save user record to database
        User savedUser = userRepository.save(body);

        String jwtTokenEmail = JwtUtils.createJwtToken(savedUser.getEmail());
        String verificationLink = "http://127.0.0.1:8080/verify-email?toke="+ jwtTokenEmail;
        String emailContent = "Click the link below to verify your email \n"+ verificationLink;

        emailService.sendEmail(savedUser.getEmail(), "Verify your email", emailContent );
        ResponseBody responseBody = new ResponseBody(201, true, "User registered Successfully", savedUser);


        //send verification email
        return ApiUtils.apiRespose(responseBody);
    }

    public Object loginUser(LoginRequestBody body){
        //Check if user exist
        User existingUser = userRepository.findByEmail(body.getEmail()).orElse(null);
        if(existingUser == null){
            return ApiUtils.apiRespose(new  ResponseBody(401, false, "Invalid email or password", null));
        }
        //Check if password matches
        boolean passwordmatched = passwordEncoder.matches(body.getPassword(), existingUser.getPassword());
        if(!passwordmatched){
            return ApiUtils.apiRespose(new  ResponseBody(401, false, "Invalid email or password", null));
        }
        //check if email is verified
        if(!existingUser.isVerified()){
            return ApiUtils.apiRespose(new  ResponseBody(401, false, "Email not verified", null));
        }
        // Generate Jwt
        String jwtToken = JwtUtils.createJwtToken(existingUser.getEmail());
        // return success response
//        existingUser.setPassword("******");
         return ApiUtils.apiRespose(new  ResponseBody(201, true, "User logged in successfully", jwtToken));
    }

    public Object getLoggedUser(){
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if(user == null){
            return ApiUtils.apiRespose(new  ResponseBody(404, false, "User not found", null));
        }
//        user.setPassword("******");
        return ApiUtils.apiRespose(new  ResponseBody(200, true, "User fetched successfully", user));

    }
}
