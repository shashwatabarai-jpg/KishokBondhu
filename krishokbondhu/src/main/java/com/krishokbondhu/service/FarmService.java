package com.krishokbondhu.service;

import com.krishokbondhu.model.*;
import com.krishokbondhu.repository.FarmerRepository;
import com.krishokbondhu.repository.ListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business logic. Data now lives in MySQL, so it stays after restart. */
@Service
@Transactional
public class FarmService {
    private final FarmerRepository farmerRepository;
    private final ListingRepository listingRepository;

    public FarmService(FarmerRepository farmerRepository, ListingRepository listingRepository) {
        this.farmerRepository = farmerRepository;
        this.listingRepository = listingRepository;
    }

    /** প্রথমবার চালালে ডেমো data বসায়; পরে আর বসায় না। */
    public void seedIfEmpty() {
        if (farmerRepository.count() == 0) {
            farmerRepository.save(new Farmer("রহিম উদ্দিন", "01700-000000"));
            addCrop("rice", "আমন ধান", 2.5);
            addCrop("vegetable", "ফুলকপি", 0.5);
        }
        if (listingRepository.count() == 0) {
            addListing("আলু", "করিম মিয়া", "01800-111111", "বগুড়া", 500, 28);
            addListing("আমন ধান", "সালমা বেগম", "01900-222222", "দিনাজপুর", 1200, 42);
        }
    }

    /** Factory: returns the right subclass; callers only see "Crop". */
    public Crop addCrop(String type, String name, double area) {
        Farmer farmer = getFarmer();
        Crop crop = switch (type) {
            case "rice" -> new Rice(name, area);
            case "wheat" -> new Wheat(name, area);
            default -> new Vegetable(name, area);
        };
        farmer.addCrop(crop);
        farmerRepository.save(farmer);
        return crop;
    }

    public void deleteCrop(Long id) {
        getFarmer().removeCrop(id);
    }

    @Transactional(readOnly = true)
    public Farmer getFarmer() {
        return farmerRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("কোনো কৃষক পাওয়া যায়নি"));
    }

    public void addListing(String crop, String farmerName, String phone,
                           String district, double qty, double price) {
        listingRepository.save(new Listing(crop, farmerName, phone, district, qty, price));
    }

    @Transactional(readOnly = true)
    public List<Listing> getListings() {
        return listingRepository.findAllByOrderByIdDesc();
    }
}
