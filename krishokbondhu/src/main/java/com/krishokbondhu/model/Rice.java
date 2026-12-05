package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("RICE")
public class Rice extends Crop {
    protected Rice() { }

    public Rice(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 1600; }
    @Override public int shelfLifeDays()        { return 180; }
    @Override public String getType()           { return "rice"; }
}
