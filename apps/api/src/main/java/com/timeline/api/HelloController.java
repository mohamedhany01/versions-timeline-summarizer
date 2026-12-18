package com.timeline.api;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minimal Hello World controller to verify the API is up. */
@RestController
public class HelloController {

    @GetMapping({"/", "/api/hello"})
    public Map<String, String> hello() {
        return Map.of("message", "Hello World from Timeline API!");
    }
}
