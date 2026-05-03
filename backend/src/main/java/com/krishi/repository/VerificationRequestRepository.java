package com.krishi.repository;

import com.krishi.model.VerificationRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VerificationRequestRepository extends MongoRepository<VerificationRequest, String> {
}
