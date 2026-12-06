package com.lockstock.lockstockbackend.dto;

import com.lockstock.lockstockbackend.entity.enums.TipoOperazione;
import com.lockstock.lockstockbackend.entity.enums.TipoOrdine;

import java.math.BigDecimal;

public record OrdineRequest(Long idTitolo, TipoOperazione tipoOperazione, TipoOrdine tipoOrdine, Integer quantita, BigDecimal prezzoLimite) {

}
