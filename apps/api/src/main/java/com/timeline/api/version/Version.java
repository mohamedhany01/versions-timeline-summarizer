package com.timeline.api.version;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Represents a released version of a product. */
@Data
@Document(collection = "versions")
public class Version {

    @Id
    private String id;

    @NotBlank(message = "Version number is required")
    private String number;

    private String codeName;

    @NotNull(message = "launchDate is required")
    private LocalDate launchDate;

    @NotBlank(message = "description is required")
    private String description;

    @NotBlank(message = "productId is required")
    private String productId;
}
