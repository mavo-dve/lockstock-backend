package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.ErroreResponse;
import com.lockstock.lockstockbackend.dto.PuntoStoricoResponse;
import com.lockstock.lockstockbackend.dto.TitoloResponse;
import com.lockstock.lockstockbackend.service.TitoloService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/titoli")
@Tag(name="Titoli", description = "Catalogo dei titoli e storico delle quotazioni")
public class TitoloController {

    private final TitoloService titoloService;

    public TitoloController(TitoloService titoloService){
        this.titoloService=titoloService;
    }

    @Operation(summary = "Ricerca titoli per nome, ticker o ISIN")
    @ApiResponse(responseCode = "200", description = "Elenco dei titoli trovati")
    @GetMapping // GET /api/titoli?testo=eni
    public ResponseEntity<List<TitoloResponse>> cerca(@RequestParam(required = false) String testo){
        return ResponseEntity.ok(titoloService.cerca(testo));
    }

    @Operation(summary = "Dettaglio di un titolo")
    @ApiResponse(responseCode = "200", description = "Titolo trovato")
    @ApiResponse(responseCode = "404", description = "Titolo inesistente", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @GetMapping("/{id}")  // GET /api/titoli/7
    public ResponseEntity<TitoloResponse> getTitolo(@PathVariable Long id){
        return ResponseEntity.ok(titoloService.getTitolo(id));
    }

    @Operation(summary = "Storico delle quotazioni (default: ultimi 30g)")
    @ApiResponse(responseCode = "200", description = "Punti dello storico, dal più vecchiio")
    @ApiResponse(responseCode = "400", description = "Data non valida", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @ApiResponse(responseCode = "404", description = "Titolo inesistente", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
    @GetMapping("/{id}/storico")    // GET /api/titoli/7/storico?da...
    public ResponseEntity<List<PuntoStoricoResponse>> getStorico(@PathVariable Long id,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime da,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime a){
        return ResponseEntity.ok(titoloService.getStorico(id, da, a));
    }
}
