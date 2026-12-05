package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("WHEAT")
public class Wheat extends Crop {
    protected Wheat() { }

    public Wheat(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 1000; }
    @Override public int shelfLifeDays()        { return 180; }
    @Override public String getType()           { return "wheat"; }
}
