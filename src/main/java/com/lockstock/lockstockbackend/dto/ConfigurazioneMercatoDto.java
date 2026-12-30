package com.lockstock.lockstockbackend.dto;

import com.lockstock.lockstockbackend.entity.enums.StatoManuale;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalTime;

public record ConfigurazioneMercatoDto(
        @NotNull LocalTime oraApertura,
        @NotNull LocalTime oraChiusura,
        @NotNull Boolean apertoLunedi,
        @NotNull Boolean apertoMartedi,
        @NotNull Boolean apertoMercoledi,
        @NotNull Boolean apertoGiovedi,
        @NotNull Boolean apertoVenerdi,
        @NotNull Boolean apertoSabato,
        @NotNull Boolean apertoDomenica,
        @NotNull StatoManuale statoManuale,
        @NotNull @PositiveOrZero @Digits(integer=7, fraction=2) BigDecimal commissioneFissa,
        @NotNull @Positive @Digits(integer=7, fraction=2) BigDecimal saldoIniziale
) {}
