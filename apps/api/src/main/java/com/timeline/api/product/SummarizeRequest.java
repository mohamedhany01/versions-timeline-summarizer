package com.timeline.api.product;

import java.time.LocalDate;

/** Request payload for summarizing a product's version timeline. */
public record SummarizeRequest(LocalDate from, LocalDate to, String focus) {}
