package com.gcu.user.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController
{
    // only shows the page, Spring Security handles the POST to /login
    @GetMapping("/login")
    public String login()
    {
        return "login";
    }
}
