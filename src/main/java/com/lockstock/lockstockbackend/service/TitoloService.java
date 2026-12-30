package com.lockstock.lockstockbackend.service;

import com.lockstock.lockstockbackend.dto.CreaTitoloRequest;
import com.lockstock.lockstockbackend.dto.ModificaTitoloRequest;
import com.lockstock.lockstockbackend.dto.PuntoStoricoResponse;
import com.lockstock.lockstockbackend.dto.TitoloResponse;
import com.lockstock.lockstockbackend.entity.Azione;
import com.lockstock.lockstockbackend.entity.Etf;
import com.lockstock.lockstockbackend.entity.StoricoQuotazione;
import com.lockstock.lockstockbackend.entity.Titolo;
import com.lockstock.lockstockbackend.entity.enums.Valuta;
import com.lockstock.lockstockbackend.exception.RisorsaNonTrovataException;
import com.lockstock.lockstockbackend.repository.StoricoQuotazioneRepository;
import com.lockstock.lockstockbackend.repository.TitoloRepository;
import org.springframework.beans.factory.annotation.Value;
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

    @Transactional
    public TitoloResponse creaTitolo(CreaTitoloRequest r){
        Titolo t = switch (r.tipo()){
            case AZIONE -> new Azione();
            case ETF -> new Etf();
        };
        t.setTicker(r.ticker());
        t.setIsin(r.isin());
        t.setNome(r.nome());
        t.setDescrizione(r.descrizione());
        t.setQuotazione(r.quotazione());
        t.setValuta(Valuta.EUR);
        t.setQuantitaDisponibile(r.quantitaDisponibile());
        t=titoloRepository.save(t);
        storicoQuotazioneRepository.save(new StoricoQuotazione(t, t.getQuotazione()));
        return toResponse(t);
    }

    @Transactional
    public TitoloResponse modificaTitolo(Long id, ModificaTitoloRequest r){
        Titolo t = titoloRepository.findByIdPerAggiornamento(id).orElseThrow(
                () -> new RisorsaNonTrovataException("Titolo: "+id+" non trovato")
        );
        t.setNome(r.nome());
        t.setDescrizione(r.descrizione());
        t.setQuantitaDisponibile(r.quantitaDisponibile());
        return toResponse(t);
    }

}
