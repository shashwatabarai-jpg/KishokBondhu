package com.krishokbondhu.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("BUYER")
public class Buyer extends User {
    protected Buyer() { }

    public Buyer(String name, String phone, String passwordHash) {
        super(name, phone, passwordHash);
    }

    @Override
    public String getRole() { return "buyer"; }
}
