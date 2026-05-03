package com.krishi.repository;

import com.krishi.model.MarketplaceListing;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MarketplaceListingRepository extends MongoRepository<MarketplaceListing, Long> {
}
