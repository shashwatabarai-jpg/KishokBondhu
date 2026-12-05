package com.krishokbondhu.controller;

import com.krishokbondhu.model.Crop;
import com.krishokbondhu.model.Farmer;
import com.krishokbondhu.service.FarmService;
import com.krishokbondhu.service.FileStorageService;
import com.krishokbondhu.service.OrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {
    private final FarmService service;
    private final OrderService orderService;
    private final FileStorageService files;

    public HomeController(FarmService service, OrderService orderService, FileStorageService files) {
        this.service = service;
        this.orderService = orderService;
        this.files = files;
    }

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        Farmer farmer = principal == null ? null : service.findFarmer(principal.getName()).orElse(null);
        model.addAttribute("farmer", farmer);
        model.addAttribute("listingCount", service.getListings().size());
        model.addAttribute("latest", service.latestListings(4, false));
        model.addAttribute("urgentDeals", service.latestListings(4, true));
        if (farmer != null) {
            List<Crop> atRisk = farmer.getCrops().stream().filter(Crop::isAtRisk).toList();
            model.addAttribute("atRisk", atRisk);
        }
        model.addAttribute("commissionRate", orderService.getCommissionRate());
        return "index";
    }

    // ---------- ফসল (শুধু কৃষক) ----------

    @GetMapping("/crops")
    public String crops(Model model, Principal principal) {
        Farmer farmer = service.requireFarmer(principal.getName());
        model.addAttribute("farmer", farmer);
        model.addAttribute("atRiskCount", farmer.getCrops().stream().filter(Crop::isAtRisk).count());
        return "crops";
    }

    @PostMapping("/crops")
    public String addCrop(@RequestParam String type,
                          @RequestParam String name,
                          @RequestParam double area,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate harvestDate,
                          Principal principal) {
        if (!name.isBlank() && area > 0) {
            service.addCrop(principal.getName(), type, name.trim(), area, harvestDate);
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
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate harvestDate,
                           Principal principal) {
        if (!name.isBlank() && area > 0) {
            service.updateCrop(principal.getName(), id, name.trim(), area, harvestDate);
        }
        return "redirect:/crops";
    }

    @PostMapping("/crops/{id}/delete")
    public String deleteCrop(@PathVariable Long id, Principal principal) {
        service.deleteCrop(principal.getName(), id);
        return "redirect:/crops";
    }

    // ---------- বাজার ----------

    /** বাজার সবাই দেখতে পারে; অর্ডার, চ্যাট ও ফোন নম্বরের জন্য লগইন লাগে। cropId দিলে ফর্ম আগে থেকে ভরা আসে। */
    @GetMapping("/market")
    public String market(@RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "false") boolean urgent,
                         @RequestParam(required = false) Long cropId,
                         Model model, Principal principal) {
        model.addAttribute("listings", service.searchListings(q, urgent));
        model.addAttribute("q", q);
        model.addAttribute("onlyUrgent", urgent);
        model.addAttribute("commissionRate", orderService.getCommissionRate());

        if (cropId != null && principal != null) {
            service.findFarmer(principal.getName())
                    .flatMap(f -> f.getCrops().stream().filter(c -> c.getId().equals(cropId)).findFirst())
                    .ifPresent(c -> {
                        model.addAttribute("prefName", c.getName());
                        model.addAttribute("prefQty", Math.round(c.expectedYield()));
                        model.addAttribute("prefExpiry", c.getExpiryDate());
                        model.addAttribute("prefUrgent", c.isAtRisk());
                    });
        }
        return "market";
    }

    @PostMapping("/market")
    public String addListing(@RequestParam String crop,
                             @RequestParam String district,
                             @RequestParam double quantity,
                             @RequestParam double price,
                             @RequestParam(defaultValue = "false") boolean urgent,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiry,
                             @RequestParam(required = false) MultipartFile image,
                             Principal principal, RedirectAttributes ra) {
        // শুধু কৃষক বিজ্ঞাপন দিতে পারে; ক্রেতা হলে কিছু হয় না
        if (service.findFarmer(principal.getName()).isEmpty()
                || crop.isBlank() || district.isBlank() || quantity <= 0 || price <= 0) {
            return "redirect:/market";
        }
        String saved;
        try {
            saved = files.saveImage(image);
        } catch (IllegalArgumentException | IOException e) {
            ra.addFlashAttribute("flashError", "market.err.image");
            return "redirect:/market";
        }
        try {
            service.addListing(principal.getName(), crop.trim(), district.trim(), quantity, price,
                    urgent, expiry, saved);
        } catch (RuntimeException e) {
            files.delete(saved);
            throw e;
        }
        ra.addFlashAttribute("flashOk", "market.ok.posted");
        return "redirect:/market";
    }

    @GetMapping("/market/{id}/edit")
    public String editListingForm(@PathVariable Long id, Model model, Principal principal) {
        var listing = service.findOwnListing(principal.getName(), id);
        if (listing == null) {
            return "redirect:/market";
        }
        model.addAttribute("listing", listing);
        model.addAttribute("commissionRate", orderService.getCommissionRate());
        return "edit-listing";
    }

    @PostMapping("/market/{id}/edit")
    public String editListing(@PathVariable Long id,
                              @RequestParam String crop,
                              @RequestParam String district,
                              @RequestParam double quantity,
                              @RequestParam double price,
                              @RequestParam(defaultValue = "false") boolean urgent,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiry,
                              @RequestParam(required = false) MultipartFile image,
                              Principal principal, RedirectAttributes ra) {
        if (crop.isBlank() || district.isBlank() || quantity <= 0 || price <= 0) {
            return "redirect:/market";
        }
        String saved;
        try {
            saved = files.saveImage(image);
        } catch (IllegalArgumentException | IOException e) {
            ra.addFlashAttribute("flashError", "market.err.image");
            return "redirect:/market";
        }
        service.updateListing(principal.getName(), id, crop.trim(), district.trim(), quantity, price,
                urgent, expiry, saved);
        ra.addFlashAttribute("flashOk", "market.ok.updated");
        return "redirect:/market";
    }

    @PostMapping("/market/{id}/delete")
    public String deleteListing(@PathVariable Long id, Principal principal) {
        service.deleteListing(principal.getName(), id);
        return "redirect:/market";
    }
}
