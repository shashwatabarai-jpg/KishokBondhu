package com.krishokbondhu.controller;

import com.krishokbondhu.service.FarmService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {
    private final FarmService service;

    public HomeController(FarmService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("farmer", service.getFarmer());
        model.addAttribute("listingCount", service.getListings().size());
        return "index";
    }

    @GetMapping("/crops")
    public String crops(Model model) {
        model.addAttribute("farmer", service.getFarmer());
        return "crops";
    }

    @PostMapping("/crops")
    public String addCrop(@RequestParam String type,
                          @RequestParam String name,
                          @RequestParam double area) {
        if (!name.isBlank() && area > 0) {
            service.addCrop(type, name.trim(), area);
        }
        return "redirect:/crops";
    }

    @PostMapping("/crops/{id}/delete")
    public String deleteCrop(@PathVariable Long id) {
        service.deleteCrop(id);
        return "redirect:/crops";
    }

    @GetMapping("/market")
    public String market(Model model) {
        model.addAttribute("listings", service.getListings());
        return "market";
    }

    @PostMapping("/market")
    public String addListing(@RequestParam String crop,
                             @RequestParam String farmerName,
                             @RequestParam String phone,
                             @RequestParam String district,
                             @RequestParam double quantity,
                             @RequestParam double price) {
        if (!crop.isBlank() && quantity > 0 && price > 0) {
            service.addListing(crop.trim(), farmerName.trim(), phone.trim(), district.trim(), quantity, price);
        }
        return "redirect:/market";
    }
}
