package com.lockstock.lockstockbackend.dto;

import com.lockstock.lockstockbackend.entity.enums.TipoTitolo;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreaTitoloRequest(
        @NotNull TipoTitolo tipo,
        @NotBlank @Size(max=10) String ticker,
        @NotBlank @Size(max=100) String nome,
        @NotBlank @Pattern(regexp = "[A-Z]{2}[A-Z0-9]{9}[0-9]", message = "formato ISIN non valido") String isin,
        @Size(max=1000) String descrizione,
        @NotNull @Positive @Digits(integer = 7, fraction = 2) BigDecimal quotazione,
        @NotNull @PositiveOrZero Integer quantitaDisponibile
        ) {
}
