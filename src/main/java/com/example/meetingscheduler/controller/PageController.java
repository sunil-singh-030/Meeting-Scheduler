package com.example.meetingscheduler.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/index", "/index.html"})
    public String dashboard() {
        return "index";
    }

    @GetMapping({"/rooms", "/rooms.html"})
    public String rooms() {
        return "rooms";
    }

    @GetMapping({"/bookings", "/bookings.html"})
    public String bookings() {
        return "bookings";
    }

    @GetMapping({"/availability", "/availability.html"})
    public String availability() {
        return "availability";
    }

    @GetMapping({"/optimizer", "/optimizer.html"})
    public String optimizer() {
        return "optimizer";
    }

    @GetMapping({"/login"})
    public String login() {
        return "login";
    }
}
