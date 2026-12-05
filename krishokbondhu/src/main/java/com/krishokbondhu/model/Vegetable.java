package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("VEGETABLE")
public class Vegetable extends Crop {
    protected Vegetable() { }

    public Vegetable(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 4000; }
    @Override public int shelfLifeDays()        { return 5; }
    @Override public String getType()           { return "vegetable"; }
}
