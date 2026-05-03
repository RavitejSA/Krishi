package com.krishi.service;

import com.krishi.model.Bid;
import com.krishi.model.MarketplaceListing;
import com.krishi.model.User;
import com.krishi.repository.MarketplaceListingRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class MarketplaceService {

    private final MarketplaceListingRepository marketplaceListingRepository;
    private final TransactionService transactionService;
    private final UserService userService;

    public MarketplaceService(MarketplaceListingRepository marketplaceListingRepository, TransactionService transactionService, UserService userService) {
        this.marketplaceListingRepository = marketplaceListingRepository;
        this.transactionService = transactionService;
        this.userService = userService;
    }

    public List<MarketplaceListing> getListings() {
        List<MarketplaceListing> listings = marketplaceListingRepository.findAll();
        listings.sort(Comparator.comparing(MarketplaceListing::getId, Comparator.nullsLast(Long::compareTo)).reversed());
        return listings;
    }

    public MarketplaceListing addListing(MarketplaceListing listing, String sellerUsername) {
        if (listing.getId() == null) {
            Long nextId = marketplaceListingRepository.findAll().stream()
                    .map(MarketplaceListing::getId)
                    .filter(id -> id != null)
                    .max(Long::compareTo)
                    .orElse(0L) + 1L;
            listing.setId(nextId);
        }
        User user = userService.findByUsername(sellerUsername).orElse(null);
        String sellerDisplayName = sellerUsername;
        if (user != null && user.getFullName() != null && !user.getFullName().isBlank()) {
            sellerDisplayName = user.getFullName();
        }
        listing.setSeller(sellerDisplayName);
        listing.setSellerUsername(sellerUsername);
        return marketplaceListingRepository.save(listing);
    }

    public Bid addBid(Long listingId, Bid bid, String buyerUsername) {
        Optional<MarketplaceListing> listingOpt = marketplaceListingRepository.findById(listingId);
        if (listingOpt.isEmpty()) {
            throw new IllegalArgumentException("Listing not found");
        }

        MarketplaceListing listing = listingOpt.get();
        Long nextBidId = listing.getBids().stream()
                .map(Bid::getId)
                .filter(id -> id != null)
                .max(Long::compareTo)
                .orElse(0L) + 1L;

        bid.setId(nextBidId);
        if (bid.getStatus() == null || bid.getStatus().isBlank()) {
            bid.setStatus("PENDING");
        }
        bid.setBuyer(buyerUsername);

        listing.getBids().add(bid);
        marketplaceListingRepository.save(listing);
        return bid;
    }

    public void updateBidStatus(Long listingId, Long bidId, String status, String actingUsername) {
        Optional<MarketplaceListing> listingOpt = marketplaceListingRepository.findById(listingId);
        if (listingOpt.isEmpty()) {
            throw new IllegalArgumentException("Listing not found");
        }

        MarketplaceListing listing = listingOpt.get();
        if (listing.getSellerUsername() != null && !listing.getSellerUsername().equalsIgnoreCase(actingUsername)) {
            throw new IllegalArgumentException("You can only manage bids for your own listings");
        }
        Bid matchedBid = null;
        boolean updated = false;
        for (Bid bid : listing.getBids()) {
            if (bidId.equals(bid.getId())) {
                bid.setStatus(status);
                matchedBid = bid;
                updated = true;
                break;
            }
        }

        if (!updated) {
            throw new IllegalArgumentException("Bid not found");
        }

        marketplaceListingRepository.save(listing);
        if ("ACCEPTED".equalsIgnoreCase(status) && matchedBid != null) {
            transactionService.recordAcceptedTrade(listing, matchedBid);
        }
    }

    public void deleteListing(Long listingId) {
        if (!marketplaceListingRepository.existsById(listingId)) {
            throw new IllegalArgumentException("Listing not found");
        }
        marketplaceListingRepository.deleteById(listingId);
    }
}
