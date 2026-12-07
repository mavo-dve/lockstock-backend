package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.CreaPortafoglioRequest;
import com.lockstock.lockstockbackend.dto.ErroreResponse;
import com.lockstock.lockstockbackend.dto.PortafoglioResponse;
import com.lockstock.lockstockbackend.dto.PosizioneResponse;
import com.lockstock.lockstockbackend.service.PortafoglioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/portafogli")
@Tag(name="Portafogli", description = "Portafogli dell'utente e titoli posseduti")
public class PortafoglioController {
    private final PortafoglioService portafoglioService;

    public PortafoglioController(PortafoglioService portafoglioService) {
        this.portafoglioService = portafoglioService;
    }

    @Operation(summary = "Portafogli dell'utente")
    @ApiResponse(responseCode = "200", description = "Elenco dei portafogli")
    @GetMapping
    public ResponseEntity<List<PortafoglioResponse>> getMieiPortafogli(){
        return ResponseEntity.ok(portafoglioService.getMieiPortafogli());
    }

    @Operation(summary = "Crea portafoglio con saldo iniziale")
    @ApiResponse(responseCode = "201", description = "Portafoglio creato")
    @ApiResponse(responseCode = "400", description = "Nome mancante o troppo lungo", content = @Content(schema= @Schema(implementation = ErroreResponse.class)))
    @PostMapping
    public ResponseEntity<PortafoglioResponse> creaPortafoglio(@Valid @RequestBody CreaPortafoglioRequest richiesta){
        PortafoglioResponse creato = portafoglioService.creaPortafoglio(richiesta);
        URI uri = URI.create("/api/portafogli/"+creato.id());
        return ResponseEntity.created(uri).body(creato);
    }

    @Operation(summary = "Dettaglio di un portafoglio")
    @ApiResponse(responseCode = "200", description = "Portafoglio trovato")
    @ApiResponse(responseCode = "404", description = "Portafoglio inesistente o di un altro utente", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<PortafoglioResponse> getPortafoglio(@PathVariable Long id){
        return ResponseEntity.ok(portafoglioService.getPortafoglio(id));
    }

    @Operation(summary = "Titoli posseduti nel portafoglio")
    @ApiResponse(responseCode = "200", description = "Posizioni del portafoglio")
    @ApiResponse(responseCode = "404", description = "Portafoglio inesistente o di un altro utente", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @GetMapping("/{id}/posizioni")
    public ResponseEntity<List<PosizioneResponse>> getPosizioni(@PathVariable Long id){
        return ResponseEntity.ok(portafoglioService.getPosizioni(id));
    }
}
