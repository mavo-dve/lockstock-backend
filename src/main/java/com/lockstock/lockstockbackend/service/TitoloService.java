package com.lockstock.lockstockbackend.service;

import com.lockstock.lockstockbackend.dto.PuntoStoricoResponse;
import com.lockstock.lockstockbackend.dto.TitoloResponse;
import com.lockstock.lockstockbackend.entity.Etf;
import com.lockstock.lockstockbackend.entity.Titolo;
import com.lockstock.lockstockbackend.exception.RisorsaNonTrovataException;
import com.lockstock.lockstockbackend.repository.StoricoQuotazioneRepository;
import com.lockstock.lockstockbackend.repository.TitoloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TitoloService {
    private final TitoloRepository titoloRepository;
    private final StoricoQuotazioneRepository storicoQuotazioneRepository;

    public TitoloService(TitoloRepository titoloRepository, StoricoQuotazioneRepository storicoQuotazioneRepository){
        this.titoloRepository=titoloRepository;
        this.storicoQuotazioneRepository=storicoQuotazioneRepository;
    }

    @Transactional(readOnly = true)
    public List<TitoloResponse> cerca(String testo){
        String filtro = (testo == null) ? "" : testo.trim();
        return titoloRepository.cerca(filtro).stream().map(this::toResponse).toList();
    }


    @Transactional(readOnly = true)
    public TitoloResponse getTitolo(Long id) {
        Titolo titolo = titoloRepository.findById(id).orElseThrow(
                () -> new RisorsaNonTrovataException("Titolo: "+id+" non trovato")
        );
        return toResponse(titolo);
    }

    @Transactional(readOnly = true)
    public List<PuntoStoricoResponse> getStorico(Long id, LocalDateTime da, LocalDateTime a){
        if(!titoloRepository.existsById(id)){
            throw new RisorsaNonTrovataException("Titolo "+id+" non trovato");
        }
        if(a == null){
            a=LocalDateTime.now();
        }
        if(da == null) {
            da = a.minusDays(30);
        }
        return storicoQuotazioneRepository.findStorico(id, da, a);
    }


    private TitoloResponse toResponse(Titolo t){
        String tipo = (t instanceof Etf) ? "ETF" : "AZIONE";
        return new TitoloResponse(t.getId(), t.getTicker(), t.getNome(), t.getIsin(), t.getDescrizione(), tipo, t.getQuotazione(), t.getQuantitaDisponibile());
    }
}
