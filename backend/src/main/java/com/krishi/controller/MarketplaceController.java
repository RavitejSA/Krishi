package com.krishi.controller;

import com.krishi.model.Bid;
import com.krishi.model.MarketplaceListing;
import com.krishi.service.MarketplaceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceController {

    private final MarketplaceService marketplaceService;

    public MarketplaceController(MarketplaceService marketplaceService) {
        this.marketplaceService = marketplaceService;
    }

    @GetMapping
    public List<MarketplaceListing> getListings() {
        return marketplaceService.getListings();
    }

    @PreAuthorize("hasRole('FARMER')")
    @PostMapping
    public MarketplaceListing addListing(@RequestBody MarketplaceListing listing, Authentication authentication) {
        return marketplaceService.addListing(listing, authentication.getName());
    }

    @PreAuthorize("hasRole('BUYER')")
    @PostMapping("/{listingId}/bid")
    public ResponseEntity<?> placeBid(@PathVariable Long listingId, @RequestBody Bid bid, Authentication authentication) {
        try {
            return ResponseEntity.ok(marketplaceService.addBid(listingId, bid, authentication.getName()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    @PreAuthorize("hasRole('FARMER')")
    @PutMapping("/{listingId}/bid/{bidId}")
    public ResponseEntity<String> updateBidStatus(@PathVariable Long listingId, @PathVariable Long bidId, @RequestParam String status, Authentication authentication) {
        try {
            marketplaceService.updateBidStatus(listingId, bidId, status, authentication.getName());
            return ResponseEntity.ok("Bid status updated");
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage().toLowerCase().contains("own listings")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{listingId}")
    public ResponseEntity<String> deleteListing(@PathVariable Long listingId) {
        try {
            marketplaceService.deleteListing(listingId);
            return ResponseEntity.ok("Listing deleted");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
}
