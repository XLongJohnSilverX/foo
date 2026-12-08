package com.jasondellapenna.capstone;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;

@RestController
@RequestMapping("/user")
class UserController {

    @GetMapping
    public ArrayList<User> getAllUsers(){
        return null;
    }

}
