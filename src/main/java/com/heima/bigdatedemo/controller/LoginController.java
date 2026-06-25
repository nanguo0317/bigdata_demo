package com.heima.bigdatedemo.controller;

import com.heima.bigdatedemo.utils.JwtUtils;
import com.heima.bigdatedemo.utils.UserHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    @PostMapping("/api/login")
    public String login(@RequestParam String username, @RequestParam String password) {
        if ("admin".equals(username) && "123456".equals(password)) {
            return JwtUtils.createJWT("admin");
        }
        return "0";
    }
}
