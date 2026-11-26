package com.krishokbondhu.controller;

import com.krishokbondhu.model.Farmer;
import com.krishokbondhu.service.FarmService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class HomeController {
    private final FarmService service;

    public HomeController(FarmService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        Farmer farmer = principal == null ? null : service.findFarmer(principal.getName()).orElse(null);
        model.addAttribute("farmer", farmer);
        model.addAttribute("listingCount", service.getListings().size());
        return "index";
    }

    // ---------- ফসল (শুধু কৃষক) ----------

    @GetMapping("/crops")
    public String crops(Model model, Principal principal) {
        model.addAttribute("farmer", service.requireFarmer(principal.getName()));
        return "crops";
    }

    @PostMapping("/crops")
    public String addCrop(@RequestParam String type,
                          @RequestParam String name,
                          @RequestParam double area,
                          Principal principal) {
        if (!name.isBlank() && area > 0) {
            service.addCrop(principal.getName(), type, name.trim(), area);
        }
        return "redirect:/crops";
    }

    @GetMapping("/crops/{id}/edit")
    public String editCropForm(@PathVariable Long id, Model model, Principal principal) {
        var crop = service.findCrop(principal.getName(), id);
        if (crop == null) {
            return "redirect:/crops";
        }
        model.addAttribute("crop", crop);
        return "edit-crop";
    }

    @PostMapping("/crops/{id}/edit")
    public String editCrop(@PathVariable Long id,
                           @RequestParam String name,
                           @RequestParam double area,
                           Principal principal) {
        if (!name.isBlank() && area > 0) {
            service.updateCrop(principal.getName(), id, name.trim(), area);
        }
        return "redirect:/crops";
    }

    @PostMapping("/crops/{id}/delete")
    public String deleteCrop(@PathVariable Long id, Principal principal) {
        service.deleteCrop(principal.getName(), id);
        return "redirect:/crops";
    }

    // ---------- বাজার ----------

    @GetMapping("/market")
    public String market(Model model) {
        model.addAttribute("listings", service.getListings());
        return "market";
    }

    @PostMapping("/market")
    public String addListing(@RequestParam String crop,
                             @RequestParam String district,
                             @RequestParam double quantity,
                             @RequestParam double price,
                             Principal principal) {
        // শুধু কৃষক বিজ্ঞাপন দিতে পারে; ক্রেতা হলে কিছু হয় না
        if (service.findFarmer(principal.getName()).isPresent()
                && !crop.isBlank() && !district.isBlank() && quantity > 0 && price > 0) {
            service.addListing(principal.getName(), crop.trim(), district.trim(), quantity, price);
        }
        return "redirect:/market";
    }

    @GetMapping("/market/{id}/edit")
    public String editListingForm(@PathVariable Long id, Model model, Principal principal) {
        var listing = service.findOwnListing(principal.getName(), id);
        if (listing == null) {
            return "redirect:/market";
        }
        model.addAttribute("listing", listing);
        return "edit-listing";
    }

    @PostMapping("/market/{id}/edit")
    public String editListing(@PathVariable Long id,
                              @RequestParam String crop,
                              @RequestParam String district,
                              @RequestParam double quantity,
                              @RequestParam double price,
                              Principal principal) {
        if (!crop.isBlank() && !district.isBlank() && quantity > 0 && price > 0) {
            service.updateListing(principal.getName(), id, crop.trim(), district.trim(), quantity, price);
        }
        return "redirect:/market";
    }

    @PostMapping("/market/{id}/delete")
    public String deleteListing(@PathVariable Long id, Principal principal) {
        service.deleteListing(principal.getName(), id);
        return "redirect:/market";
    }
}
