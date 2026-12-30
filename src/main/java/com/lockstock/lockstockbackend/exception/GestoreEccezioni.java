package com.lockstock.lockstockbackend.exception;

import com.lockstock.lockstockbackend.dto.ErroreResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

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

    @ExceptionHandler(ConfigurazioneNonValidaException.class)
    public ResponseEntity<ErroreResponse> configurazioneNonValida(ConfigurazioneNonValidaException e){
        return crea(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ErroreResponse> lockNonOttenuto(){
        return crea(HttpStatus.CONFLICT, "Risorsa occupata da un'altra operazione, riprova");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroreResponse> vincoloViolato(){
        return crea(HttpStatus.CONFLICT, "Dati in conflitto con queli esistenti");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroreResponse> datiNonValidi(MethodArgumentNotValidException e){
        String mess = e.getBindingResult().getFieldErrors().stream().map(err -> err.getField() + ": "+ err.getDefaultMessage()).collect(Collectors.joining("; "));
        return crea(HttpStatus.BAD_REQUEST, mess);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroreResponse> corpoNonLeggibile(){
        return crea(HttpStatus.BAD_REQUEST, "Corpo della richiesta mancante o non valido");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroreResponse> parametroNonValido(MethodArgumentTypeMismatchException e){
        return crea(HttpStatus.BAD_REQUEST, "Parametro "+e.getName()+ " non valido");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroreResponse> accessoNegato(){
        return crea(HttpStatus.FORBIDDEN, "Non hai i permessi per questo perazione");
    }


    private ResponseEntity<ErroreResponse> crea(HttpStatus status, String messaggio){
        ErroreResponse corpo = new ErroreResponse(status.value(), status.getReasonPhrase(), messaggio, LocalDateTime.now());
        return ResponseEntity.status(status).body(corpo);
    }
}
