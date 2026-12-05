package com.krishokbondhu.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** ক্রেতা ও বিক্রেতার মধ্যে একটি বিজ্ঞাপন নিয়ে কথোপকথনের একটি বার্তা। */
@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long listingId;
    private String listingTitle;
    private String sellerPhone;
    private String buyerPhone;
    private String senderPhone;

    @Column(length = 1000)
    private String body;

    private LocalDateTime createdAt;

    protected ChatMessage() { }

    public ChatMessage(Long listingId, String listingTitle, String sellerPhone,
                       String buyerPhone, String senderPhone, String body) {
        this.listingId = listingId;
        this.listingTitle = listingTitle;
        this.sellerPhone = sellerPhone;
        this.buyerPhone = buyerPhone;
        this.senderPhone = senderPhone;
        this.body = body;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId()               { return id; }
    public Long getListingId()        { return listingId; }
    public String getListingTitle()   { return listingTitle; }
    public String getSellerPhone()    { return sellerPhone; }
    public String getBuyerPhone()     { return buyerPhone; }
    public String getSenderPhone()    { return senderPhone; }
    public String getBody()           { return body; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
}
