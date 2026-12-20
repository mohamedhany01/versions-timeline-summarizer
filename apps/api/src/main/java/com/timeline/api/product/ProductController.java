package com.timeline.api.product;

import com.timeline.api.version.Version;
import com.timeline.api.version.VersionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** REST endpoints for listing products, their versions, and timeline summaries. */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final VersionRepository versionRepository;
    private final ProductSummaryService productSummaryService;

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String vendorId) {
        if (vendorId != null && !vendorId.isBlank()) {
            return productRepository.findByVendorId(vendorId);
        }
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable String id) {
        return productRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @GetMapping("/{id}/versions")
    public List<Version> listVersions(@PathVariable String id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return versionRepository.findByProductIdOrderByLaunchDateAsc(id);
    }

    @PostMapping("/{id}/summarize")
    public SummarizeResponse summarize(
            @PathVariable String id, @RequestBody(required = false) SummarizeRequest request) {
        return productSummaryService.summarize(id, request);
    }
}
