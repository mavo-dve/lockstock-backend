package com.lockstock.lockstockbackend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info=@Info(
        title="LockStock API",
        version = "1.0",
        description = "Simulatore di borsa: titoli, portafogli e ordini MARKET/LIMIT"
))
public class OpenApiConfig {

}
