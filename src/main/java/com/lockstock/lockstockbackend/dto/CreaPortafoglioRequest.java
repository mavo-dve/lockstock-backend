package com.lockstock.lockstockbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreaPortafoglioRequest(@NotBlank(message = "il nome del portafoglio è obbligatorio") @Size(max = 100, message = "il nome può avere al massimo 100 caratteri") String nome) {
}


