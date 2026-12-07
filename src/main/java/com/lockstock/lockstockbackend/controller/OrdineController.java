package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.OrdineRequest;
import com.lockstock.lockstockbackend.entity.enums.StatoOrdine;
import com.lockstock.lockstockbackend.service.OrdineService;
import jakarta.validation.Valid;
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
public class OrdineController {
    private final OrdineService ordineService;

     public OrdineController(OrdineService ordineService){
         this.ordineService=ordineService;
     }

     @PostMapping("/portafogli/{idPortafoglio}/ordini")
     public ResponseEntity<OrdineResponse> inserisci(@PathVariable Long idPortafoglio, @Valid @RequestBody OrdineRequest richiesta){
         OrdineResponse r = ordineService.inserisci(idPortafoglio, richiesta);
         if(r.statoOrdine() == StatoOrdine.REJECTED){
             return ResponseEntity.status(HttpStatus.CONFLICT).body(r);
         }
         return ResponseEntity.status(HttpStatus.CREATED).body(r);
     }

     @GetMapping("/ordini")
     public ResponseEntity<PagedModel<OrdineResponse>> getMieiOrdini(@RequestParam(required = false)StatoOrdine stato, @PageableDefault(size=20, sort = "dataInserimento", direction = Sort.Direction.DESC) Pageable pageable){
        return ResponseEntity.ok(new PagedModel<>
                (ordineService.getMieiOrdini(stato, pageable)));
     }

     @DeleteMapping("/ordini/{id}")
     public ResponseEntity<OrdineResponse> annulla(@PathVariable Long id){
        return ResponseEntity.ok(ordineService.annulla(id));
     }
}
