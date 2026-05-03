package com.krishi.service;

import com.krishi.model.Bid;
import com.krishi.model.MarketplaceListing;
import com.krishi.model.TransactionRecord;
import com.krishi.model.User;
import com.krishi.repository.TransactionRecordRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransactionService {

    private final TransactionRecordRepository transactionRecordRepository;

    public TransactionService(TransactionRecordRepository transactionRecordRepository) {
        this.transactionRecordRepository = transactionRecordRepository;
    }

    public void recordAcceptedTrade(MarketplaceListing listing, Bid bid) {
        if (listing.getId() == null || bid.getId() == null) {
            return;
        }
        if (transactionRecordRepository.existsByListingIdAndBidId(listing.getId(), bid.getId())) {
            return;
        }

        TransactionRecord record = new TransactionRecord();
        record.setListingId(listing.getId());
        record.setBidId(bid.getId());
        record.setCrop(listing.getCrop());
        record.setQuantity(listing.getQty());
        record.setAgreedPrice(bid.getBidAmount());
        record.setLocation(listing.getLocation());
        record.setSeller(listing.getSeller());
        record.setBuyer(bid.getBuyer());
        record.setStatus("COMPLETED");
        record.setCreatedAt(Instant.now());

        transactionRecordRepository.save(record);
    }

    public List<TransactionRecord> getAllTransactions() {
        return transactionRecordRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<TransactionRecord> getTransactionsForUser(User user) {
        Map<String, TransactionRecord> unique = new LinkedHashMap<>();

        addRecords(unique, transactionRecordRepository.findBySellerIgnoreCaseOrBuyerIgnoreCase(user.getUsername(), user.getUsername()));
        if (user.getFullName() != null && !user.getFullName().isBlank()) {
            addRecords(unique, transactionRecordRepository.findBySellerIgnoreCaseOrBuyerIgnoreCase(user.getFullName(), user.getFullName()));
        }

        List<TransactionRecord> result = new ArrayList<>(unique.values());
        result.sort(Comparator.comparing(TransactionRecord::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        return result;
    }

    private void addRecords(Map<String, TransactionRecord> unique, List<TransactionRecord> records) {
        for (TransactionRecord record : records) {
            if (record.getId() != null) {
                unique.put(record.getId(), record);
            }
        }
    }
}
