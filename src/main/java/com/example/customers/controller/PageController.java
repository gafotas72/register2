package com.example.customers.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    /**
     * Returns the login page.
     *
     * @return the login view name
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Returns the index page.
     *
     * @return the index view name
     */
    @GetMapping("/index.html")
    public String index() {
        return "index";
    }

    /**
     * Redirects root path to index page.
     *
     * @return redirect to index page
     */
    @GetMapping("/")
    public String root() {
        return "redirect:/index.html";
    }
}
