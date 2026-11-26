package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("BUYER")
public class Buyer extends User {
    protected Buyer() { }

    public Buyer(String name, String phone) {
        super(name, phone);
    }

    @Override
    public String getRole() { return "ক্রেতা"; }
}
