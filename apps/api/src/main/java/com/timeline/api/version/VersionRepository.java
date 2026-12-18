package com.timeline.api.version;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

/** MongoDB repository for {@link Version} documents. */
public interface VersionRepository extends MongoRepository<Version, String> {

    List<Version> findByProductIdOrderByLaunchDateAsc(String productId);

    Optional<Version> findByProductIdAndNumber(String productId, String number);
}
