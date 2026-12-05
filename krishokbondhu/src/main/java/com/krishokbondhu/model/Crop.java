package com.krishokbondhu.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** ABSTRACTION + INHERITANCE base: every crop has area, but yield rules and shelf life differ. */
@Entity
@Table(name = "crops")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "crop_type")
public abstract class Crop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double areaInAcre;

    /** ফসল কাটার তারিখ (ঐচ্ছিক)। এর ওপর ভিত্তি করে কবে নষ্ট হতে পারে তা হিসাব হয়। */
    private LocalDate harvestDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id")
    private Farmer farmer;

    protected Crop() { }   // JPA-র জন্য দরকার

    protected Crop(String name, double areaInAcre) {
        this.name = name;
        this.areaInAcre = areaInAcre;
    }

    public Long getId()             { return id; }
    public String getName()         { return name; }
    public double getAreaInAcre()   { return areaInAcre; }
    public LocalDate getHarvestDate() { return harvestDate; }

    public void setName(String name)              { this.name = name; }
    public void setAreaInAcre(double areaInAcre)  { this.areaInAcre = areaInAcre; }
    public void setHarvestDate(LocalDate d)       { this.harvestDate = d; }

    // শুধু Farmer.addCrop() ব্যবহার করবে (একই package)
    void setFarmer(Farmer farmer) { this.farmer = farmer; }

    /** Each subclass supplies its own numbers. */
    protected abstract double yieldKgPerAcre();

    /** কাটার পর কত দিন ভালো থাকে (মোটামুটি ধারণা)। সবজি-ফলের মেয়াদ কম, ধান-গমের বেশি। */
    public abstract int shelfLifeDays();

    /** ফসলের ধরনের কোড: "rice", "wheat", "vegetable" বা "fruit"। লেখা (বাংলা/English) আসে messages ফাইল থেকে। */
    public abstract String getType();

    /** Shared logic that relies on the subclass method (POLYMORPHISM). */
    public double expectedYield() {
        return areaInAcre * yieldKgPerAcre();
    }

    /** দ্রুত নষ্ট হয় এমন ফসল (১৪ দিন বা কম)। */
    public boolean isPerishable() {
        return shelfLifeDays() <= 14;
    }

    /** কাটার তারিখ + মেয়াদ = সম্ভাব্য শেষ তারিখ; কাটার তারিখ না থাকলে null। */
    public LocalDate getExpiryDate() {
        return harvestDate == null ? null : harvestDate.plusDays(shelfLifeDays());
    }

    /** আর কত দিন ভালো থাকবে (ঋণাত্মক হলে মেয়াদ পার); তারিখ না থাকলে null। */
    public Long daysLeft() {
        LocalDate e = getExpiryDate();
        return e == null ? null : ChronoUnit.DAYS.between(LocalDate.now(), e);
    }

    /** "unknown" | "fresh" | "soon" (দ্রুত বিক্রি করা উচিত) | "expired". */
    public String getFreshness() {
        Long d = daysLeft();
        if (d == null) return "unknown";
        if (d < 0) return "expired";
        return d <= (isPerishable() ? 2 : 30) ? "soon" : "fresh";
    }

    /** তাড়াতাড়ি বিক্রি করা দরকার কি না। */
    public boolean isAtRisk() {
        String f = getFreshness();
        return "soon".equals(f) || "expired".equals(f);
    }
}
