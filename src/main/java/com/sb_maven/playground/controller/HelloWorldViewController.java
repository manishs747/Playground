package com.sb_maven.playground.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/view")
public class HelloWorldViewController {

    @GetMapping("/hello")
    public String helloWorldView(Model model) {
        model.addAttribute("message", "Hello, World!");
        return "hello";
    }
}
