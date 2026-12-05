package com.krishokbondhu.repository;

import com.krishokbondhu.model.MarketOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<MarketOrder, Long> {
    List<MarketOrder> findByBuyerPhoneOrderByIdDesc(String buyerPhone);

    List<MarketOrder> findBySellerPhoneOrderByIdDesc(String sellerPhone);
}
