package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("FRUIT")
public class Fruit extends Crop {
    protected Fruit() { }

    public Fruit(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 3000; }
    @Override public int shelfLifeDays()        { return 7; }
    @Override public String getType()           { return "fruit"; }
}
