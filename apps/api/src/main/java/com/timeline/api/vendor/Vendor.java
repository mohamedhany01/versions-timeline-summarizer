package com.timeline.api.vendor;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Represents a software or hardware vendor (e.g. Microsoft). */
@Data
@Document(collection = "vendors")
public class Vendor {

    @Id
    private String id;

    @NotBlank(message = "Vendor name is required")
    private String name;
}
