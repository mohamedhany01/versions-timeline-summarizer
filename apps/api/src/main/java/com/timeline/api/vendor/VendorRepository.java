package com.timeline.api.vendor;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

/** MongoDB repository for {@link Vendor} documents. */
public interface VendorRepository extends MongoRepository<Vendor, String> {

    Optional<Vendor> findByName(String name);
}
