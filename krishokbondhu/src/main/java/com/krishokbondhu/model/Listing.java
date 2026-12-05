package com.krishokbondhu.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "listings")
public class Listing implements Sellable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cropName;
    private String farmerName;
    private String phone;
    private String district;
    private double quantityKg;
    private double pricePerKg;

    // নতুন ফিল্ড: পুরোনো সারিতে null থাকতে পারে, তাই wrapper type
    private Boolean urgent;          // নষ্ট হওয়ার আগে তাড়াতাড়ি বিক্রি
    private LocalDate expiryDate;    // সম্ভাব্য শেষ তারিখ
    private String imageFile;        // আপলোড করা ছবির ফাইলের নাম

    protected Listing() { }   // JPA-র জন্য দরকার

    public Listing(String cropName, String farmerName, String phone, String district,
                   double quantityKg, double pricePerKg,
                   boolean urgent, LocalDate expiryDate, String imageFile) {
        this.cropName = cropName;
        this.farmerName = farmerName;
        this.phone = phone;
        this.district = district;
        this.quantityKg = quantityKg;
        this.pricePerKg = pricePerKg;
        this.urgent = urgent;
        this.expiryDate = expiryDate;
        this.imageFile = imageFile;
    }

    public Long getId()           { return id; }
    public String getFarmerName() { return farmerName; }
    public String getPhone()      { return phone; }
    public String getDistrict()   { return district; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getImageFile()  { return imageFile; }

    public void setImageFile(String imageFile) { this.imageFile = imageFile; }

    public void update(String cropName, String district, double quantityKg, double pricePerKg,
                       boolean urgent, LocalDate expiryDate) {
        this.cropName = cropName;
        this.district = district;
        this.quantityKg = quantityKg;
        this.pricePerKg = pricePerKg;
        this.urgent = urgent;
        this.expiryDate = expiryDate;
    }

    /** অর্ডার গ্রহণ করলে স্টক কমে। */
    public void reduceQuantity(double kg) {
        this.quantityKg = Math.max(0, this.quantityKg - kg);
    }

    public boolean isUrgent() { return Boolean.TRUE.equals(urgent); }

    public String getImageUrl() { return imageFile == null ? null : "/uploads/" + imageFile; }

    /** আর কত দিন বাকি; তারিখ না থাকলে null। */
    public Long daysLeft() {
        return expiryDate == null ? null : ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    public boolean isExpired() {
        Long d = daysLeft();
        return d != null && d < 0;
    }

    @Override public String getTitle()       { return cropName; }
    @Override public double getQuantityKg()  { return quantityKg; }
    @Override public double getPricePerKg()  { return pricePerKg; }
}
