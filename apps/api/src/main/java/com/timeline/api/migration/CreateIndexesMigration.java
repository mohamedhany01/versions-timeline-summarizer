package com.timeline.api.migration;

import com.timeline.api.product.Product;
import com.timeline.api.vendor.Vendor;
import com.timeline.api.version.Version;
import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

/** Creates initial MongoDB indexes for vendors, products, and versions before seeding. */
@ChangeUnit(id = "001-create-indexes", order = "001", author = "timeline")
public class CreateIndexesMigration {

    private static final String IDX_VENDOR_NAME = "idx_vendor_name_unique";
    private static final String IDX_PRODUCT_VENDOR_NAME = "idx_product_vendor_name_unique";
    private static final String IDX_VERSION_PRODUCT_NUMBER = "idx_version_product_number_unique";
    private static final String IDX_VERSION_PRODUCT_LAUNCH = "idx_version_product_launch_date";

    @Execution
    public void execute(MongoTemplate mongoTemplate) {
        mongoTemplate
                .indexOps(Vendor.class)
                .createIndex(new Index().on("name", Sort.Direction.ASC).unique().named(IDX_VENDOR_NAME));

        mongoTemplate
                .indexOps(Product.class)
                .createIndex(new Index()
                        .on("vendorId", Sort.Direction.ASC)
                        .on("name", Sort.Direction.ASC)
                        .unique()
                        .named(IDX_PRODUCT_VENDOR_NAME));

        mongoTemplate
                .indexOps(Version.class)
                .createIndex(new Index()
                        .on("productId", Sort.Direction.ASC)
                        .on("number", Sort.Direction.ASC)
                        .unique()
                        .named(IDX_VERSION_PRODUCT_NUMBER));

        mongoTemplate
                .indexOps(Version.class)
                .createIndex(new Index()
                        .on("productId", Sort.Direction.ASC)
                        .on("launchDate", Sort.Direction.ASC)
                        .named(IDX_VERSION_PRODUCT_LAUNCH));
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(Vendor.class).dropIndex(IDX_VENDOR_NAME);
        mongoTemplate.indexOps(Product.class).dropIndex(IDX_PRODUCT_VENDOR_NAME);
        mongoTemplate.indexOps(Version.class).dropIndex(IDX_VERSION_PRODUCT_NUMBER);
        mongoTemplate.indexOps(Version.class).dropIndex(IDX_VERSION_PRODUCT_LAUNCH);
    }
}
