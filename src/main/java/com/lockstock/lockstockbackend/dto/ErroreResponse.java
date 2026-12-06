package com.lockstock.lockstockbackend.dto;

import java.time.LocalDateTime;

public record ErroreResponse(int status, String errore, String messaggio, LocalDateTime timestamp) {

}
