package com.lockstock.lockstockbackend.service;

import com.lockstock.lockstockbackend.entity.StoricoQuotazione;
import com.lockstock.lockstockbackend.entity.Titolo;
import com.lockstock.lockstockbackend.exception.RisorsaNonTrovataException;
import com.lockstock.lockstockbackend.repository.StoricoQuotazioneRepository;
import com.lockstock.lockstockbackend.repository.TitoloRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class QuotazioneService {
    private final TitoloRepository titoloRepository;
    private final StoricoQuotazioneRepository storicoQuotazioneRepository;
    private final BigDecimal variazioneMax;
    private static final BigDecimal PREZZO_MINIMO = new BigDecimal("0.01");

    public QuotazioneService(TitoloRepository titoloRepository, StoricoQuotazioneRepository storicoQuotazioneRepository, @Value("${lockstock.scheduler.variazione-max}") BigDecimal variazioneMax){
        this.titoloRepository=titoloRepository;
        this.storicoQuotazioneRepository=storicoQuotazioneRepository;
        this.variazioneMax=variazioneMax;
    }

    @Transactional
    public BigDecimal aggiornaPrezzo(Long idTitolo){
        Titolo titolo = titoloRepository.findByIdPerAggiornamento(idTitolo).orElseThrow(
                () -> new RisorsaNonTrovataException("Titolo: "+idTitolo+" non trovato")
        );
        BigDecimal nuovo = calcolaNuovoPrezzo(titolo.getQuotazione());
        titolo.setQuotazione(nuovo);
        storicoQuotazioneRepository.save(new StoricoQuotazione(titolo, nuovo));
        return nuovo;
    }


    private BigDecimal calcolaNuovoPrezzo(BigDecimal vecchio){
        double max = variazioneMax.doubleValue();
        double v = ThreadLocalRandom.current().nextDouble(-max, max);
        BigDecimal fattore = BigDecimal.ONE.add(BigDecimal.valueOf(v));
        BigDecimal nuovo = vecchio.multiply(fattore).setScale(2, RoundingMode.HALF_UP);
        return nuovo.max(PREZZO_MINIMO);
    }





}
