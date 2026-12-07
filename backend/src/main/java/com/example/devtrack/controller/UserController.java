package com.example.devtrack.controller;

import com.example.devtrack.dto.UserSummary;
import com.example.devtrack.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping("/developers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserSummary> developers() { return userService.listAssignableUsers(); }
}
