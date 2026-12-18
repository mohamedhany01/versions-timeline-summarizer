package com.timeline.api.vendor;

import com.timeline.api.product.Product;
import com.timeline.api.product.ProductRepository;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** REST endpoints for managing vendors and listing their products. */
@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorRepository vendorRepository;
    private final ProductRepository productRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vendor create(@Valid @RequestBody Vendor vendor) {
        vendor.setId(null);
        return vendorRepository.save(vendor);
    }

    @GetMapping
    public List<Vendor> list() {
        return vendorRepository.findAll();
    }

    @GetMapping("/{id}")
    public Vendor getById(@PathVariable String id) {
        return vendorRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
    }

    @GetMapping("/{id}/products")
    public List<Product> listProducts(@PathVariable String id) {
        if (!vendorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found");
        }
        return productRepository.findByVendorId(id);
    }
}
