package com.krishokbondhu.model;

import jakarta.persistence.*;

/** ABSTRACTION + INHERITANCE base: every crop has area, but yield rules differ. */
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id")
    private Farmer farmer;

    protected Crop() { }   // JPA-র জন্য দরকার

    protected Crop(String name, double areaInAcre) {
        this.name = name;
        this.areaInAcre = areaInAcre;
    }

    public Long getId()           { return id; }
    public String getName()       { return name; }
    public double getAreaInAcre() { return areaInAcre; }

    public void setName(String name)              { this.name = name; }
    public void setAreaInAcre(double areaInAcre)  { this.areaInAcre = areaInAcre; }

    // শুধু Farmer.addCrop() ব্যবহার করবে (একই package)
    void setFarmer(Farmer farmer) { this.farmer = farmer; }

    /** Each subclass supplies its own numbers. */
    protected abstract double yieldKgPerAcre();

    /** ফসলের ধরনের কোড: "rice", "wheat" বা "vegetable"। লেখা (বাংলা/English) আসে messages ফাইল থেকে। */
    public abstract String getType();

    /** Shared logic that relies on the subclass method (POLYMORPHISM). */
    public double expectedYield() {
        return areaInAcre * yieldKgPerAcre();
    }
}
