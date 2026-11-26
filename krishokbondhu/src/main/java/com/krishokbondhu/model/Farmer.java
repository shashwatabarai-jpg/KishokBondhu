package com.krishokbondhu.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** INHERITANCE: Farmer is-a User. COMPOSITION: Farmer has many Crops. */
@Entity
@DiscriminatorValue("FARMER")
public class Farmer extends User {
    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Crop> crops = new ArrayList<>();

    protected Farmer() { }

    public Farmer(String name, String phone, String passwordHash) {
        super(name, phone, passwordHash);
    }

    public void addCrop(Crop crop) {
        crop.setFarmer(this);
        crops.add(crop);
    }

    /** তালিকা থেকে সরালে orphanRemoval-এর কারণে database থেকেও মুছে যায়। */
    public void removeCrop(Long cropId) {
        crops.removeIf(c -> c.getId().equals(cropId));
    }

    public List<Crop> getCrops() { return Collections.unmodifiableList(crops); }

    public double totalExpectedYield() {
        double sum = 0;
        for (Crop c : crops) {
            sum += c.expectedYield();   // POLYMORPHISM: each crop calculates differently
        }
        return sum;
    }

    @Override
    public String getRole() { return "farmer"; }
}
