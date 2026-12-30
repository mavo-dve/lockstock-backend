package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.ConfigurazioneMercatoDto;
import com.lockstock.lockstockbackend.dto.ErroreResponse;
import com.lockstock.lockstockbackend.dto.ModificaTitoloRequest;
import com.lockstock.lockstockbackend.dto.TitoloResponse;
import com.lockstock.lockstockbackend.service.MercatoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('AMMINISTRATORE')")
@ApiResponse(responseCode = "403", description = "Server il ruolo ammiistratore",
        content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
@RequestMapping("/api/admin/mercato/configurazione")
@Tag(name="Admin - Mercato", description = "Orari, stato e parametri del mercato")
public class AdminMercatoController {
    private final MercatoService mercatoService;

    public AdminMercatoController(MercatoService mercatoService){this.mercatoService=mercatoService;}

    @Operation(summary = "Configurazione attuale del mercato")
    @ApiResponse(responseCode = "200", description = "Configurazione attuale")
    @GetMapping
    public ResponseEntity<ConfigurazioneMercatoDto> getConfigurazione(){
        return ResponseEntity.ok(mercatoService.getConfigurazione());
    }

    @Operation(summary = "Modifica la cofigurazione del mercato")
    @ApiResponse(responseCode = "200", description = "Configurazione modificata")
    @ApiResponse(responseCode = "400", description = "Dati non validi",
            content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @PutMapping()
    public ResponseEntity<ConfigurazioneMercatoDto> modificaConfigurazione(@Valid @RequestBody ConfigurazioneMercatoDto richiesta){
        return ResponseEntity.ok(mercatoService.modificaConfigurazione(richiesta));
    }


}
