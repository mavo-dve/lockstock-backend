package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.PuntoStoricoResponse;
import com.lockstock.lockstockbackend.dto.TitoloResponse;
import com.lockstock.lockstockbackend.service.TitoloService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/titoli")
public class TitoloController {

    private final TitoloService titoloService;

    public TitoloController(TitoloService titoloService){
        this.titoloService=titoloService;
    }

    @GetMapping    // GET /api/titoli?testo=eni
    public ResponseEntity<List<TitoloResponse>> cerca(@RequestParam(required = false) String testo){
        return ResponseEntity.ok(titoloService.cerca(testo));
    }

    @GetMapping("/{id}")  // GET /api/titoli/7
    public ResponseEntity<TitoloResponse> getTitolo(@PathVariable Long id){
        return ResponseEntity.ok(titoloService.getTitolo(id));
    }

    @GetMapping("/{id}/storico")    // GET /api/titoli/7/storico?da...
    public ResponseEntity<List<PuntoStoricoResponse>> getStorico(@PathVariable Long id,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime da,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime a){
        return ResponseEntity.ok(titoloService.getStorico(id, da, a));
    }
}
