package com.lockstock.lockstockbackend.dto;

import com.lockstock.lockstockbackend.entity.enums.TipoOperazione;
import com.lockstock.lockstockbackend.entity.enums.TipoOrdine;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrdineRequest(@NotNull Long idTitolo, @NotNull TipoOperazione tipoOperazione, @NotNull TipoOrdine tipoOrdine, @NotNull @Positive Integer quantita, @Positive BigDecimal prezzoLimite) {

}
