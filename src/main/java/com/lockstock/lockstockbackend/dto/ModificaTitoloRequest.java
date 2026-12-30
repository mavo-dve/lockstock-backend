package com.lockstock.lockstockbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ModificaTitoloRequest(
        @NotBlank @Size(max=100) String nome,
        @Size(max=1000) String descrizione,
        @NotNull @PositiveOrZero Integer quantitaDisponibile
        ) {
}
