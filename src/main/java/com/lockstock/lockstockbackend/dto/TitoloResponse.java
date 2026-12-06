package com.lockstock.lockstockbackend.dto;

import java.math.BigDecimal;

public record TitoloResponse(Long id, String ticker, String nome, String isin, String descrizione, String tipo, BigDecimal quotazione, Integer quantitaDisponibile) {}
