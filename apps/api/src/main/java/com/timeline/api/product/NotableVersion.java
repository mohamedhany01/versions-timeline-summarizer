package com.timeline.api.product;

/** A notable version highlighted in the timeline summary. */
public record NotableVersion(String number, String launchDate, String reason) {}
