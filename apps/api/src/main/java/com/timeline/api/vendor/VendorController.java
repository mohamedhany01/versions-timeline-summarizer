package com.timeline.api.vendor;

import com.timeline.api.product.Product;
import com.timeline.api.product.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** REST endpoints for listing vendors and their products. */
@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorRepository vendorRepository;
    private final ProductRepository productRepository;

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
