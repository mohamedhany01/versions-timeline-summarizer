package com.timeline.api.migration;

import com.timeline.api.product.Product;
import com.timeline.api.product.ProductRepository;
import com.timeline.api.vendor.Vendor;
import com.timeline.api.vendor.VendorRepository;
import com.timeline.api.version.Version;
import com.timeline.api.version.VersionRepository;
import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import java.time.LocalDate;
import java.util.List;

/** Seeds initial vendors, products, and versions after schema indexes are created. */
@ChangeUnit(id = "002-seed-initial-data", order = "002", author = "timeline")
public class SeedInitialDataMigration {

    @Execution
    public void execute(
            VendorRepository vendorRepository,
            ProductRepository productRepository,
            VersionRepository versionRepository) {
        Vendor microsoft = saveVendor(vendorRepository, "Microsoft");
        Vendor apple = saveVendor(vendorRepository, "Apple");

        Product windows11 = saveProduct(productRepository, "Windows 11", microsoft.getId());
        Product typescript = saveProduct(productRepository, "TypeScript", microsoft.getId());
        Product macos = saveProduct(productRepository, "macOS", apple.getId());

        List<Version> seeds = List.of(
                version(
                        "21H2",
                        "Sun Valley",
                        LocalDate.of(2021, 10, 5),
                        "Initial Windows 11 release.",
                        windows11.getId()),
                version(
                        "22H2",
                        null,
                        LocalDate.of(2022, 9, 20),
                        "Added Start menu folders, taskbar overflow, and accessibility updates.",
                        windows11.getId()),
                version(
                        "24H2",
                        "Hudson Valley",
                        LocalDate.of(2024, 10, 1),
                        "Annual feature update with Copilot+ PC enhancements and Wi-Fi 7 support.",
                        windows11.getId()),
                version(
                        "5.0",
                        null,
                        LocalDate.of(2023, 3, 16),
                        "Introduced ECMAScript decorators, const type parameters, and smaller package size.",
                        typescript.getId()),
                version(
                        "5.5",
                        null,
                        LocalDate.of(2024, 6, 20),
                        "Added inferred type predicates and regular expression syntax checking.",
                        typescript.getId()),
                version(
                        "14.0",
                        "Sonoma",
                        LocalDate.of(2023, 9, 26),
                        "Added desktop widgets, Game Mode, and video conferencing presenter overlay.",
                        macos.getId()),
                version(
                        "15.0",
                        "Sequoia",
                        LocalDate.of(2024, 9, 16),
                        "Introduced iPhone Mirroring, window tiling, and Passwords app.",
                        macos.getId()));

        for (Version seed : seeds) {
            versionRepository
                    .findByProductIdAndNumber(seed.getProductId(), seed.getNumber())
                    .orElseGet(() -> versionRepository.save(seed));
        }
    }

    @RollbackExecution
    public void rollback(
            VendorRepository vendorRepository,
            ProductRepository productRepository,
            VersionRepository versionRepository) {
        versionRepository.deleteAll();
        productRepository.deleteAll();
        vendorRepository.deleteAll();
    }

    private static Vendor saveVendor(VendorRepository repository, String name) {
        return repository.findByName(name).orElseGet(() -> {
            Vendor vendor = new Vendor();
            vendor.setName(name);
            return repository.save(vendor);
        });
    }

    private static Product saveProduct(ProductRepository repository, String name, String vendorId) {
        return repository.findByVendorIdAndName(vendorId, name).orElseGet(() -> {
            Product product = new Product();
            product.setName(name);
            product.setVendorId(vendorId);
            return repository.save(product);
        });
    }

    private static Version version(
            String number, String codeName, LocalDate launchDate, String description, String productId) {
        Version version = new Version();
        version.setNumber(number);
        version.setCodeName(codeName);
        version.setLaunchDate(launchDate);
        version.setDescription(description);
        version.setProductId(productId);
        return version;
    }
}
