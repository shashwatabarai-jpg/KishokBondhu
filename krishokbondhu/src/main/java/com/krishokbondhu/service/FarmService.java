package com.krishokbondhu.service;

import com.krishokbondhu.model.*;
import com.krishokbondhu.repository.FarmerRepository;
import com.krishokbondhu.repository.ListingRepository;
import com.krishokbondhu.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Business logic. Data lives in MySQL, so it stays after restart. */
@Service
@Transactional
public class FarmService {
    private final UserRepository userRepository;
    private final FarmerRepository farmerRepository;
    private final ListingRepository listingRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService files;

    public FarmService(UserRepository userRepository,
                       FarmerRepository farmerRepository,
                       ListingRepository listingRepository,
                       PasswordEncoder passwordEncoder,
                       FileStorageService files) {
        this.userRepository = userRepository;
        this.farmerRepository = farmerRepository;
        this.listingRepository = listingRepository;
        this.passwordEncoder = passwordEncoder;
        this.files = files;
    }

    // ---------- অ্যাকাউন্ট ----------

    /**
     * মোবাইল নম্বর এক ফরম্যাটে আনে: বাংলা অঙ্ক, স্পেস, ড্যাশ, +88 সরিয়ে 01XXXXXXXXX।
     * বাংলাদেশি নম্বর না হলে null ফেরত দেয়।
     */
    public static String normalizePhone(String raw) {
        if (raw == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (char ch : raw.toCharArray()) {
            if (ch >= '০' && ch <= '৯') {
                sb.append((char) ('0' + (ch - '০')));
            } else if (!Character.isWhitespace(ch) && ch != '-') {
                sb.append(ch);
            }
        }
        String p = sb.toString();
        if (p.startsWith("+88")) {
            p = p.substring(3);
        } else if (p.startsWith("88") && p.length() == 13) {
            p = p.substring(2);
        }
        return p.matches("01[3-9]\\d{8}") ? p : null;
    }

    @Transactional(readOnly = true)
    public boolean phoneTaken(String phone) {
        return userRepository.existsByPhone(phone);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUser(String phone) {
        return userRepository.findByPhone(phone);
    }

    /** role = "buyer" হলে ক্রেতা, নইলে কৃষক। পাসওয়ার্ড হ্যাশ করে রাখা হয়। */
    public User register(String name, String phone, String role, String rawPassword) {
        String hash = passwordEncoder.encode(rawPassword);
        User user = "buyer".equals(role)
                ? new Buyer(name, phone, hash)
                : new Farmer(name, phone, hash);
        return userRepository.save(user);
    }

    // ---------- ফসল (শুধু লগইন করা কৃষকের নিজের) ----------

    @Transactional(readOnly = true)
    public Optional<Farmer> findFarmer(String phone) {
        return farmerRepository.findByPhone(phone);
    }

    @Transactional(readOnly = true)
    public Farmer requireFarmer(String phone) {
        return farmerRepository.findByPhone(phone)
                .orElseThrow(() -> new IllegalStateException("Farmer not found"));
    }

    /** Factory: returns the right subclass; callers only see "Crop". */
    public Crop addCrop(String phone, String type, String name, double area, LocalDate harvestDate) {
        Farmer farmer = requireFarmer(phone);
        Crop crop = switch (type) {
            case "rice" -> new Rice(name, area);
            case "wheat" -> new Wheat(name, area);
            case "fruit" -> new Fruit(name, area);
            default -> new Vegetable(name, area);
        };
        crop.setHarvestDate(harvestDate);
        farmer.addCrop(crop);
        farmerRepository.save(farmer);
        return crop;
    }

    /** অন্যের ফসল খোঁজা যায় না: শুধু এই কৃষকের তালিকাতেই খোঁজা হয়। */
    @Transactional(readOnly = true)
    public Crop findCrop(String phone, Long id) {
        return requireFarmer(phone).getCrops().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /** নাম, জমির পরিমাণ ও কাটার তারিখ বদলায়; ফসলের ধরন বদলানো যায় না। */
    public void updateCrop(String phone, Long id, String name, double area, LocalDate harvestDate) {
        Crop crop = findCrop(phone, id);
        if (crop != null) {
            crop.setName(name);
            crop.setAreaInAcre(area);
            crop.setHarvestDate(harvestDate);
        }
    }

    public void deleteCrop(String phone, Long id) {
        requireFarmer(phone).removeCrop(id);
    }

    // ---------- বাজার ----------

    /** বিক্রেতার নাম ও নম্বর লগইন করা কৃষকের অ্যাকাউন্ট থেকে বসে। */
    public void addListing(String phone, String crop, String district, double qty, double price,
                           boolean urgent, LocalDate expiry, String imageFile) {
        Farmer farmer = requireFarmer(phone);
        listingRepository.save(new Listing(crop, farmer.getName(), farmer.getPhone(), district,
                qty, price, urgent, expiry, imageFile));
    }

    @Transactional(readOnly = true)
    public List<Listing> getListings() {
        return listingRepository.findAllByOrderByIdDesc();
    }

    /** খোঁজা ও ফিল্টার: তাড়াতাড়ি-বিক্রির বিজ্ঞাপন আগে, তারপর নতুনগুলো। মেয়াদ-শেষগুলো সবার শেষে। */
    @Transactional(readOnly = true)
    public List<Listing> searchListings(String q, boolean urgentOnly) {
        String needle = q == null ? "" : q.trim().toLowerCase();
        return listingRepository.findAllByOrderByIdDesc().stream()
                .filter(l -> !urgentOnly || l.isUrgent())
                .filter(l -> needle.isEmpty()
                        || l.getTitle().toLowerCase().contains(needle)
                        || l.getDistrict().toLowerCase().contains(needle))
                .sorted(Comparator.<Listing, Boolean>comparing(Listing::isExpired)
                        .thenComparing(Comparator.<Listing, Boolean>comparing(Listing::isUrgent).reversed()))
                .toList();
    }

    /** হোম পেজের জন্য: মেয়াদ-শেষ নয় এমন সবচেয়ে নতুন কয়েকটি। */
    @Transactional(readOnly = true)
    public List<Listing> latestListings(int n, boolean urgentOnly) {
        return listingRepository.findAllByOrderByIdDesc().stream()
                .filter(l -> !l.isExpired())
                .filter(l -> !urgentOnly || l.isUrgent())
                .limit(n)
                .toList();
    }

    /** শুধু বিজ্ঞাপনের মালিক (মোবাইল নম্বর মিললে) নিজের বিজ্ঞাপন পায়; নইলে null। */
    @Transactional(readOnly = true)
    public Listing findOwnListing(String phone, Long id) {
        return listingRepository.findById(id)
                .filter(l -> l.getPhone().equals(phone))
                .orElse(null);
    }

    /** newImage null হলে পুরোনো ছবি থেকে যায়; নইলে পুরোনোটা মুছে নতুনটা বসে। */
    public void updateListing(String phone, Long id, String crop, String district, double qty, double price,
                              boolean urgent, LocalDate expiry, String newImage) {
        Listing l = findOwnListing(phone, id);
        if (l == null) {
            files.delete(newImage);   // মালিক না হলে আপলোড করা ছবি ফেলে দিই
            return;
        }
        l.update(crop, district, qty, price, urgent, expiry);
        if (newImage != null) {
            files.delete(l.getImageFile());
            l.setImageFile(newImage);
        }
    }

    /** বিক্রি হয়ে গেলে বা আর দরকার না হলে মালিক বিজ্ঞাপন মুছতে পারে। */
    public void deleteListing(String phone, Long id) {
        Listing l = findOwnListing(phone, id);
        if (l != null) {
            files.delete(l.getImageFile());
            listingRepository.delete(l);
        }
    }
}
