package com.timeline.api.product;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

/** MongoDB repository for {@link Product} documents. */
public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByVendorId(String vendorId);

    Optional<Product> findByVendorIdAndName(String vendorId, String name);
}
