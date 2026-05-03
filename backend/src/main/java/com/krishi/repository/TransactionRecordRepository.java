package com.krishi.repository;

import com.krishi.model.TransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRecordRepository extends MongoRepository<TransactionRecord, String> {
    boolean existsByListingIdAndBidId(Long listingId, Long bidId);
    List<TransactionRecord> findBySellerIgnoreCaseOrBuyerIgnoreCase(String seller, String buyer);
    List<TransactionRecord> findAllByOrderByCreatedAtDesc();
}
