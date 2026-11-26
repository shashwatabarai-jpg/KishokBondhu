package com.krishokbondhu.controller;

import com.krishokbondhu.service.FarmService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class AuthController {
    private final FarmService service;

    public AuthController(FarmService service) {
        this.service = service;
    }

    @GetMapping("/login")
    public String login(Principal principal) {
        return principal != null ? "redirect:/" : "login";
    }

    @GetMapping("/register")
    public String registerForm(Principal principal) {
        return principal != null ? "redirect:/" : "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String phone,
                           @RequestParam String role,
                           @RequestParam String password,
                           @RequestParam String confirm,
                           Model model) {
        String cleanName = name.trim();
        String cleanPhone = FarmService.normalizePhone(phone);

        String error = null;
        if (cleanName.isEmpty() || cleanName.length() > 100) {
            error = "register.err.name";
        } else if (cleanPhone == null) {
            error = "register.err.phone";
        } else if (password.length() < 6) {
            error = "register.err.password";
        } else if (!password.equals(confirm)) {
            error = "register.err.confirm";
        } else if (service.phoneTaken(cleanPhone)) {
            error = "register.err.exists";
        }

        if (error == null) {
            try {
                service.register(cleanName, cleanPhone, role, password);
            } catch (DataIntegrityViolationException e) {
                error = "register.err.exists";   // একই সময়ে একই নম্বরে দুজন নিবন্ধন করলে
            }
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("name", cleanName);
            model.addAttribute("phone", phone);
            model.addAttribute("role", role);
            return "register";
        }
        return "redirect:/login?registered";
    }
}
