package com.mplan.backend.controller;

import com.mplan.backend.dto.AddUsageRequest;
import com.mplan.backend.dto.UserSnapshot;
import com.mplan.backend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserSnapshot getUser() {
        return userService.getUserSnapshot();
    }

    @PostMapping("/usage")
    public Map<String, Integer> addUsage(@RequestBody(required = false) AddUsageRequest request) {
        int total = userService.addUsageSeconds(request == null ? 0 : request.getSeconds());
        return Collections.singletonMap("totalUsageSeconds", total);
    }
}
