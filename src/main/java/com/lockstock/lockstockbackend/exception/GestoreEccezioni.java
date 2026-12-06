package com.lockstock.lockstockbackend.exception;

import com.lockstock.lockstockbackend.dto.ErroreResponse;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GestoreEccezioni {

    @ExceptionHandler(RisorsaNonTrovataException.class)
    public ResponseEntity<ErroreResponse> risorsaNonTrovata(RisorsaNonTrovataException e){
        return crea(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(OrdineNonValidoException.class)
    public ResponseEntity<ErroreResponse> ordineNonValido(OrdineNonValidoException e){
        return crea(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(OrdineNonAnnullabileException.class)
    public ResponseEntity<ErroreResponse> ordineNonAnnullabile(OrdineNonAnnullabileException e){
        return crea(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(CannotAcquireLockException.class)
    public ResponseEntity<ErroreResponse> lockNonOttenuto(){
        return crea(HttpStatus.CONFLICT, "Risorsa occupata da un'altra operazione, riprova");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroreResponse> vincoloViolato(){
        return crea(HttpStatus.CONFLICT, "Dati in conflitto con queli esistenti");
    }


    private ResponseEntity<ErroreResponse> crea(HttpStatus status, String messaggio){
        ErroreResponse corpo = new ErroreResponse(status.value(), status.getReasonPhrase(), messaggio, LocalDateTime.now());
        return ResponseEntity.status(status).body(corpo);
    }
}
