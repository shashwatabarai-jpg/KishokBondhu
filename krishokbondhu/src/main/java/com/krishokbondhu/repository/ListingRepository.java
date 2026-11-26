package com.krishokbondhu.repository;

import com.krishokbondhu.model.Listing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    List<Listing> findAllByOrderByIdDesc();   // newest first
}
