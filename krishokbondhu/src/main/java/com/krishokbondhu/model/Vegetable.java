package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("VEGETABLE")
public class Vegetable extends Crop {
    protected Vegetable() { }

    public Vegetable(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 4000; }
    @Override public String getCategory() { return "সবজি"; }
    @Override public String getSeason()   { return "শীতকালীন সবজি: আশ্বিন–কার্তিকে চারা লাগান"; }
    @Override public String getTip()      { return "নিয়মিত আগাছা পরিষ্কার করুন এবং সকালে বা বিকেলে সেচ দিন।"; }
}
