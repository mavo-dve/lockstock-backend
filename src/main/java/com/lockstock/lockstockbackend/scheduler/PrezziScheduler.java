package com.lockstock.lockstockbackend.scheduler;

import com.lockstock.lockstockbackend.repository.OrdineRepository;
import com.lockstock.lockstockbackend.repository.TitoloRepository;
import com.lockstock.lockstockbackend.service.MercatoService;
import com.lockstock.lockstockbackend.service.OrdineService;
import com.lockstock.lockstockbackend.service.QuotazioneService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PrezziScheduler {
    private final MercatoService mercatoService;
    private final TitoloRepository titoloRepository;
    private final QuotazioneService quotazioneService;
    private static final Logger log = LoggerFactory.getLogger(PrezziScheduler.class);
    private final OrdineRepository ordineRepository;
    private final OrdineService ordineService;

    public PrezziScheduler(MercatoService mercatoService, TitoloRepository titoloRepository, QuotazioneService quotazioneService, OrdineRepository ordineRepository, OrdineService ordineService){
        this.mercatoService=mercatoService;
        this.titoloRepository=titoloRepository;
        this.quotazioneService=quotazioneService;
        this.ordineRepository=ordineRepository;
        this.ordineService=ordineService;
    }

    @Scheduled(fixedDelayString = "${lockstock.scheduler.intervallo-ms}")
    public void aggiornaPrezzi(){
        if(!mercatoService.isAperto()) return;
        for(Long id : titoloRepository.findAllId()){
            try {
                BigDecimal prezzo = quotazioneService.aggiornaPrezzo(id);
                eseguiLimit(id, prezzo);
            }catch (PessimisticLockingFailureException e){
                log.warn("Titolo {} occupato, salta questo giro", id);
            }
        }
    }


    private void eseguiLimit(Long idTitolo, BigDecimal prezzo){
        for (Long idOrdine: ordineRepository.findIdLimitEseguibili(idTitolo, prezzo)){
            try {
                ordineService.eseguiLimit(idOrdine, idTitolo).ifPresent(
                        o -> log.info("LIMIT {} eseguito: {}", o.id(), o.statoOrdine())
                );
            }catch (PessimisticLockingFailureException e){
                log.warn("Ordine {} occupato, riprovo al prossimo giro", idOrdine);
            }
        }
    }

}
