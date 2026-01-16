package com.sb_maven.playground.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloWorldController {

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello, World!";
    }

    // Example URL: /api/greet/John?title=Mr
    @GetMapping("/greet/{name}")
    public String greetUser(@PathVariable String name, @RequestParam String title) {
        return "Hello, " + title + " " + name + "!";
    }
}
