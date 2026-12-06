package com.lockstock.lockstockbackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PuntoStoricoResponse(LocalDateTime dataOra, BigDecimal prezzo) {}
