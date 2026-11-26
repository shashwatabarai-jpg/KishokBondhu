package com.krishokbondhu.controller;

import com.krishokbondhu.model.User;
import com.krishokbondhu.service.FarmService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/** প্রতিটি পেজে "me" নামে লগইন করা ব্যবহারকারী পাঠায়, লগইন না থাকলে null। */
@ControllerAdvice
public class CurrentUserAdvice {
    private final FarmService service;

    public CurrentUserAdvice(FarmService service) {
        this.service = service;
    }

    @ModelAttribute("me")
    public User me(Principal principal) {
        if (principal == null) {
            return null;
        }
        return service.findUser(principal.getName()).orElse(null);
    }
}
