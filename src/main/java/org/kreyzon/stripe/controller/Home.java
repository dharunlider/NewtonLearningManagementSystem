package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.User;
import org.kreyzon.stripe.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/home")
public class Home {
    @Autowired
    private UserService userService;


    // to get users details
    @GetMapping("/user")
    public List<User> getUser(){

        System.out.println("getting current users");

        return this.userService.getUsers();
    }

    // To get current user info.

    @GetMapping("/current-user")
    public String getLoginUser(Principal principal){
        System.out.println(principal.getName());
        return "current User";
    }
    @GetMapping("/user/{userId}")
    public User getUserById(@PathVariable String userId) {
        return userService.getUserById(userId);
    }

    @PutMapping("/user/{userId}")
    public User updateUser(@PathVariable String userId, @RequestBody User user) {
        return userService.updateUser(userId, user);
    }


}
