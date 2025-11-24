package com.rawr.cinema.controller;

import com.rawr.cinema.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }
    
    @GetMapping("/create-admin")
    public String showCreateAdminForm() {
        return "admin/create-admin";
    }
    
    @PostMapping("/create-admin")
    public String createAdmin(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String email,
                             Model model) {
        try {
            adminService.createAdmin(username, password, email);
            model.addAttribute("success", "Admin created successfully");
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create admin: " + e.getMessage());
        }
        return "admin/create-admin";
    }
}