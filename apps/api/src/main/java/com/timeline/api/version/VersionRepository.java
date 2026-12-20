package com.timeline.api.version;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

/** MongoDB repository for {@link Version} documents. */
public interface VersionRepository extends MongoRepository<Version, String> {

    List<Version> findByProductIdOrderByLaunchDateAsc(String productId);

    Optional<Version> findTopByProductIdOrderByLaunchDateDesc(String productId);

    @Query(value = "{ 'productId': ?0, 'launchDate': { '$gte': ?1, '$lte': ?2 } }", sort = "{ 'launchDate': 1 }")
    List<Version> findByProductIdAndLaunchDateRange(String productId, LocalDate from, LocalDate to);

    List<Version> findByProductIdAndLaunchDateGreaterThanEqualOrderByLaunchDateAsc(String productId, LocalDate from);

    List<Version> findByProductIdAndLaunchDateLessThanEqualOrderByLaunchDateAsc(String productId, LocalDate to);

    Optional<Version> findByProductIdAndNumber(String productId, String number);
}
