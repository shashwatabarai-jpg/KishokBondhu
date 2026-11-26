package com.krishokbondhu.model;

import jakarta.persistence.*;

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

    protected Listing() { }   // JPA-র জন্য দরকার

    public Listing(String cropName, String farmerName, String phone,
                   String district, double quantityKg, double pricePerKg) {
        this.cropName = cropName;
        this.farmerName = farmerName;
        this.phone = phone;
        this.district = district;
        this.quantityKg = quantityKg;
        this.pricePerKg = pricePerKg;
    }

    public Long getId()           { return id; }
    public String getFarmerName() { return farmerName; }
    public String getPhone()      { return phone; }
    public String getDistrict()   { return district; }

    public void update(String cropName, String district, double quantityKg, double pricePerKg) {
        this.cropName = cropName;
        this.district = district;
        this.quantityKg = quantityKg;
        this.pricePerKg = pricePerKg;
    }

    @Override public String getTitle()       { return cropName; }
    @Override public double getQuantityKg()  { return quantityKg; }
    @Override public double getPricePerKg()  { return pricePerKg; }
}
