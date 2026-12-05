package com.krishokbondhu.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * একটি অর্ডার। দাম ও কমিশন অর্ডারের সময়ই হিসাব করে রাখা হয় (snapshot),
 * তাই পরে বিজ্ঞাপন বদলালেও পুরোনো অর্ডারের হিসাব বদলায় না।
 */
@Entity
@Table(name = "market_orders")
public class MarketOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long listingId;
    private String cropName;
    private String sellerName;
    private String sellerPhone;
    private String buyerName;
    private String buyerPhone;

    private double quantityKg;
    private double pricePerKg;
    private double totalAmount;
    private double commissionRatePercent;
    private double commissionAmount;
    private double sellerAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime createdAt;

    protected MarketOrder() { }

    public MarketOrder(Listing listing, String buyerName, String buyerPhone,
                       double quantityKg, double ratePercent) {
        this.listingId = listing.getId();
        this.cropName = listing.getTitle();
        this.sellerName = listing.getFarmerName();
        this.sellerPhone = listing.getPhone();
        this.buyerName = buyerName;
        this.buyerPhone = buyerPhone;
        this.quantityKg = quantityKg;
        this.pricePerKg = listing.getPricePerKg();
        this.totalAmount = round2(quantityKg * pricePerKg);
        this.commissionRatePercent = ratePercent;
        this.commissionAmount = round2(totalAmount * ratePercent / 100.0);
        this.sellerAmount = round2(totalAmount - commissionAmount);
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public Long getId()                     { return id; }
    public Long getListingId()              { return listingId; }
    public String getCropName()             { return cropName; }
    public String getSellerName()           { return sellerName; }
    public String getSellerPhone()          { return sellerPhone; }
    public String getBuyerName()            { return buyerName; }
    public String getBuyerPhone()           { return buyerPhone; }
    public double getQuantityKg()           { return quantityKg; }
    public double getPricePerKg()           { return pricePerKg; }
    public double getTotalAmount()          { return totalAmount; }
    public double getCommissionRatePercent(){ return commissionRatePercent; }
    public double getCommissionAmount()     { return commissionAmount; }
    public double getSellerAmount()         { return sellerAmount; }
    public OrderStatus getStatus()          { return status; }
    public LocalDateTime getCreatedAt()     { return createdAt; }

    public void setStatus(OrderStatus status) { this.status = status; }

    public String getCreatedText() {
        return createdAt == null ? "" : createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public boolean isPending()   { return status == OrderStatus.PENDING; }
    public boolean isAccepted()  { return status == OrderStatus.ACCEPTED; }
    public boolean isCompleted() { return status == OrderStatus.COMPLETED; }
    public String getStatusCode(){ return status == null ? "" : status.name(); }
}
