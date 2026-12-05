package com.krishokbondhu.repository;

import com.krishokbondhu.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByListingIdAndBuyerPhoneOrderByIdAsc(Long listingId, String buyerPhone);

    Optional<ChatMessage> findFirstByListingIdAndBuyerPhoneOrderByIdDesc(Long listingId, String buyerPhone);

    List<ChatMessage> findBySellerPhoneOrBuyerPhoneOrderByIdDesc(String sellerPhone, String buyerPhone);
}
