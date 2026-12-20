package com.timeline.api.version;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** REST endpoints for listing product versions. */
@RestController
@RequestMapping("/api/versions")
@RequiredArgsConstructor
public class VersionController {

    private final VersionRepository versionRepository;

    @GetMapping
    public List<Version> list(@RequestParam(required = false) String productId) {
        if (productId != null && !productId.isBlank()) {
            return versionRepository.findByProductIdOrderByLaunchDateAsc(productId);
        }
        return versionRepository.findAll();
    }

    @GetMapping("/{id}")
    public Version getById(@PathVariable String id) {
        return versionRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Version not found"));
    }
}
