package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.ErroreResponse;
import com.lockstock.lockstockbackend.dto.OrdineRequest;
import com.lockstock.lockstockbackend.entity.enums.StatoOrdine;
import com.lockstock.lockstockbackend.service.OrdineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.lockstock.lockstockbackend.dto.OrdineResponse;


@RestController
@RequestMapping("/api")
@Tag(name="Ordini", description = "Ordini MARKET e LIMIT: inserimento, storico, annullamento")
public class OrdineController {
    private final OrdineService ordineService;

     public OrdineController(OrdineService ordineService){
         this.ordineService=ordineService;
     }

     @Operation(summary = "Inserisce un ordine MARKET o LIMIT")
     @ApiResponse(responseCode = "201", description = "Ordine eseguito (FILLED) o in attessa (PENDING) ")
     @ApiResponse(responseCode = "400", description = "Dati dell'ordine non validi", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
     @ApiResponse(responseCode = "404", description = "Portafoglio o titolo inesistente", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
     @ApiResponse(responseCode = "409", description = "Ordine rifiutato (REJECTED) e salvato ocon il motivo: mercato chiuso, saldop o quantità insufficienti", content = @Content(schema = @Schema(implementation = OrdineResponse.class)))
     @PostMapping("/portafogli/{idPortafoglio}/ordini")
     public ResponseEntity<OrdineResponse> inserisci(@PathVariable Long idPortafoglio, @Valid @RequestBody OrdineRequest richiesta){
         OrdineResponse r = ordineService.inserisci(idPortafoglio, richiesta);
         if(r.statoOrdine() == StatoOrdine.REJECTED){
             return ResponseEntity.status(HttpStatus.CONFLICT).body(r);
         }
         return ResponseEntity.status(HttpStatus.CREATED).body(r);
     }

     @Operation(summary = "Storico degli ordini, filtrabile per stato")
     @ApiResponse(responseCode = "200", description = "Pagina degli ordini")
     @ApiResponse(responseCode = "400", description = "Stato non valido", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
     @GetMapping("/ordini")
     public ResponseEntity<PagedModel<OrdineResponse>> getMieiOrdini(@RequestParam(required = false) StatoOrdine stato, @ParameterObject @PageableDefault(size=20, sort = "dataInserimento", direction = Sort.Direction.DESC) Pageable pageable){
        return ResponseEntity.ok(new PagedModel<>
                (ordineService.getMieiOrdini(stato, pageable)));
     }

     @Operation(summary = "Annulla un ordine LIMIT ancora in attesa")
     @ApiResponse(responseCode = "200", description = "Ordine annullato (CANCELLED)")
     @ApiResponse(responseCode = "404", description = "Ordine inesistente", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
     @ApiResponse(responseCode = "409", description = "Ordine non più annullabile", content = @Content(schema = @Schema(implementation = ErroreResponse.class)))
     @DeleteMapping("/ordini/{id}")
     public ResponseEntity<OrdineResponse> annulla(@PathVariable Long id){
        return ResponseEntity.ok(ordineService.annulla(id));
     }
}
