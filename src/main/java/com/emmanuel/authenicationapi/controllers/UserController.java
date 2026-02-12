package com.emmanuel.authenicationapi.controllers;

import com.emmanuel.authenicationapi.dto.LoginRequestBody;
import com.emmanuel.authenicationapi.entities.User;
import com.emmanuel.authenicationapi.services.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/users")
@CrossOrigin(origins = "*")
public class UserController {

        final UserService userService;
        public UserController(UserService userService){
            this.userService = userService;
        }

        @PostMapping("/register")
        public Object registerUser(@RequestBody User body){
            return userService.registerUser(body);
        }



    @PostMapping("/login")
    public Object loginUser(@RequestBody LoginRequestBody body){
        return userService.loginUser(body);
    }

    @GetMapping("/get-logged-in-user")
    public Object getLoggedUser(){

            return userService.getLoggedUser();
    }

}
