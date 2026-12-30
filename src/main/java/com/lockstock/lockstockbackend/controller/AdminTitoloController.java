package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.CreaTitoloRequest;
import com.lockstock.lockstockbackend.dto.ErroreResponse;
import com.lockstock.lockstockbackend.dto.ModificaTitoloRequest;
import com.lockstock.lockstockbackend.dto.TitoloResponse;
import com.lockstock.lockstockbackend.service.TitoloService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@PreAuthorize("hasRole('AMMINISTRATORE')")
@ApiResponse(responseCode = "403", description = "Server il ruolo ammiistratore",
    content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
@RequestMapping("/api/admin/titoli")
@Tag(name="Admin - Titoli", description = "Gestione dei titoli da parte dell'amministratore")
public class AdminTitoloController {
    private final TitoloService titoloService;

    public AdminTitoloController(TitoloService titoloService){this.titoloService=titoloService;}

    @Operation(summary = "Crea un nuovo Titolo")
    @ApiResponse(responseCode = "201", description = "Titolo creato")
    @ApiResponse(responseCode = "400", description = "Dati non validi",
            content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @ApiResponse(responseCode = "409", description = "Ticker o ISINI giù esistente",
            content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @PostMapping
    public ResponseEntity<TitoloResponse> creaTitolo(@Valid @RequestBody CreaTitoloRequest richiesta){
        TitoloResponse creato = titoloService.creaTitolo(richiesta);
        return ResponseEntity.created(URI.create("/api/titoli/"+creato.id())).body(creato);
    }

    @Operation(summary = "Modifica nome, descrizione e quantità di un titolo")
    @ApiResponse(responseCode = "200", description = "Titolo modificato")
    @ApiResponse(responseCode = "400", description = "Dati non validi",
        content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @ApiResponse(responseCode = "404", description = "Titolo inesistente",
        content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @ApiResponse(responseCode = "409", description = "Titolo occupato da un altra operazione",
        content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @PutMapping("/{id}")
    public ResponseEntity<TitoloResponse> modificaTitolo(@PathVariable Long id, @Valid @RequestBody ModificaTitoloRequest richiesta){
        return ResponseEntity.ok(titoloService.modificaTitolo(id, richiesta));
    }



}
