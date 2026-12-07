package com.lockstock.lockstockbackend.controller;

import com.lockstock.lockstockbackend.dto.CreaPortafoglioRequest;
import com.lockstock.lockstockbackend.dto.PortafoglioResponse;
import com.lockstock.lockstockbackend.dto.PosizioneResponse;
import com.lockstock.lockstockbackend.entity.Portafoglio;
import com.lockstock.lockstockbackend.service.PortafoglioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/portafogli")
public class PortafoglioController {
    private final PortafoglioService portafoglioService;

    public PortafoglioController(PortafoglioService portafoglioService) {
        this.portafoglioService = portafoglioService;
    }

    @GetMapping
    public ResponseEntity<List<PortafoglioResponse>> getMieiPortafogli(){
        return ResponseEntity.ok(portafoglioService.getMieiPortafogli());
    }

    @PostMapping
    public ResponseEntity<PortafoglioResponse> creaPortafoglio(@Valid @RequestBody CreaPortafoglioRequest richiesta){
        PortafoglioResponse creato = portafoglioService.creaPortafoglio(richiesta);
        URI uri = URI.create("/api/portafogli/"+creato.id());
        return ResponseEntity.created(uri).body(creato);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PortafoglioResponse> getPortafoglio(@PathVariable Long id){
        return ResponseEntity.ok(portafoglioService.getPortafoglio(id));
    }

    @GetMapping("/{id}/posizioni")
    public ResponseEntity<List<PosizioneResponse>> getPosizioni(@PathVariable Long id){
        return ResponseEntity.ok(portafoglioService.getPosizioni(id));
    }
}
