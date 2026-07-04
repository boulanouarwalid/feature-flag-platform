package com.walid.featureflagplatform.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

@OpenAPIDefinition(
    info = @Info(
        title = "Feature Flag Platform API",
        version = "1.0.0",
        description = "REST API for managing feature flags, strategies, evaluations, and audits",
        contact = @Contact(name = "Walid Boulanouar"),
        license = @License(name = "MIT")
    )
)
public class OpenApiConfig {
}
