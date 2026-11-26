package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("WHEAT")
public class Wheat extends Crop {
    protected Wheat() { }

    public Wheat(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 1000; }
    @Override public String getCategory() { return "গম"; }
    @Override public String getSeason()   { return "বীজ বপন: কার্তিকের শেষ থেকে অগ্রহায়ণের মাঝামাঝি"; }
    @Override public String getTip()      { return "বপনের ১৭–২১ দিনের মধ্যে প্রথম সেচ দিন।"; }
}
