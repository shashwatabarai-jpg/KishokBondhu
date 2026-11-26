package com.krishokbondhu.model;

/** INTERFACE: anything that can be put on the market must offer these. */
public interface Sellable {
    String getTitle();
    double getPricePerKg();
    double getQuantityKg();

    default double totalPrice() {
        return getPricePerKg() * getQuantityKg();
    }
}
