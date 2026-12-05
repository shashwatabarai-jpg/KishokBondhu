package com.krishokbondhu.service;

import com.krishokbondhu.model.*;
import com.krishokbondhu.repository.ListingRepository;
import com.krishokbondhu.repository.OrderRepository;
import com.krishokbondhu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * অর্ডার ও ওয়েবসাইটের কমিশন। কমিশন বিক্রেতার প্রাপ্য থেকে কাটা হয়।
 * ভুল হলে IllegalArgumentException ছোড়ে; message হলো messages ফাইলের key।
 */
@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final FileStorageService files;
    private final double commissionRate;

    public OrderService(OrderRepository orderRepository,
                        ListingRepository listingRepository,
                        UserRepository userRepository,
                        FileStorageService files,
                        @Value("${app.commission-rate:5}") double commissionRate) {
        this.orderRepository = orderRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.files = files;
        this.commissionRate = commissionRate;
    }

    /** শতাংশে, যেমন 5 মানে ৫%। */
    public double getCommissionRate() {
        return commissionRate;
    }

    public MarketOrder place(String buyerPhone, Long listingId, double qty) {
        User buyer = userRepository.findByPhone(buyerPhone)
                .filter(u -> !u.isFarmer())
                .orElseThrow(() -> new IllegalArgumentException("order.err.buyerOnly"));
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new IllegalArgumentException("order.err.gone"));
        if (listing.isExpired()) {
            throw new IllegalArgumentException("order.err.expired");
        }
        if (qty <= 0 || qty > listing.getQuantityKg()) {
            throw new IllegalArgumentException("order.err.qty");
        }
        return orderRepository.save(new MarketOrder(listing, buyer.getName(), buyer.getPhone(), qty, commissionRate));
    }

    @Transactional(readOnly = true)
    public List<MarketOrder> ordersFor(String phone) {
        boolean farmer = userRepository.findByPhone(phone).map(User::isFarmer).orElse(false);
        return farmer ? orderRepository.findBySellerPhoneOrderByIdDesc(phone)
                      : orderRepository.findByBuyerPhoneOrderByIdDesc(phone);
    }

    /** কৃষক অর্ডার গ্রহণ করলে বিজ্ঞাপনের স্টক কমে; স্টক শেষ হলে বিজ্ঞাপন সরে যায়। */
    public void accept(String sellerPhone, Long orderId) {
        MarketOrder o = own(orderId, sellerPhone, true);
        requireStatus(o, OrderStatus.PENDING);
        Listing l = listingRepository.findById(o.getListingId())
                .orElseThrow(() -> new IllegalArgumentException("order.err.gone"));
        if (l.getQuantityKg() < o.getQuantityKg()) {
            throw new IllegalArgumentException("order.err.stock");
        }
        l.reduceQuantity(o.getQuantityKg());
        if (l.getQuantityKg() <= 0) {
            files.delete(l.getImageFile());
            listingRepository.delete(l);
        }
        o.setStatus(OrderStatus.ACCEPTED);
    }

    public void reject(String sellerPhone, Long orderId) {
        MarketOrder o = own(orderId, sellerPhone, true);
        requireStatus(o, OrderStatus.PENDING);
        o.setStatus(OrderStatus.REJECTED);
    }

    public void complete(String sellerPhone, Long orderId) {
        MarketOrder o = own(orderId, sellerPhone, true);
        requireStatus(o, OrderStatus.ACCEPTED);
        o.setStatus(OrderStatus.COMPLETED);
    }

    public void cancel(String buyerPhone, Long orderId) {
        MarketOrder o = own(orderId, buyerPhone, false);
        requireStatus(o, OrderStatus.PENDING);
        o.setStatus(OrderStatus.CANCELLED);
    }

    private MarketOrder own(Long id, String phone, boolean asSeller) {
        MarketOrder o = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("order.err.notFound"));
        String owner = asSeller ? o.getSellerPhone() : o.getBuyerPhone();
        if (!owner.equals(phone)) {
            throw new IllegalArgumentException("order.err.notFound");
        }
        return o;
    }

    private void requireStatus(MarketOrder o, OrderStatus expected) {
        if (o.getStatus() != expected) {
            throw new IllegalArgumentException("order.err.state");
        }
    }
}
