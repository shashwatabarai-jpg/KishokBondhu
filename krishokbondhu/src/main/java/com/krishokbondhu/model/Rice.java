package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("RICE")
public class Rice extends Crop {
    protected Rice() { }

    public Rice(String name, double area) { super(name, area); }

    @Override protected double yieldKgPerAcre() { return 1600; }
    @Override public String getCategory() { return "ধান"; }
    @Override public String getSeason()   { return "আমন: আষাঢ়–শ্রাবণে রোপণ, অগ্রহায়ণে কাটা"; }
    @Override public String getTip()      { return "জমিতে ৩–৫ সেমি পানি ধরে রাখুন এবং চারা রোপণের ১৫ দিন পর ইউরিয়া দিন।"; }
}
