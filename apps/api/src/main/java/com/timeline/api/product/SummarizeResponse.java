package com.timeline.api.product;

import java.time.LocalDate;

/** Response payload containing metadata and structured LLM insights for a product's versions. */
public record SummarizeResponse(
        String productId,
        String productName,
        LocalDate from,
        LocalDate to,
        int versionCount,
        TimelineInsights insights) {}
