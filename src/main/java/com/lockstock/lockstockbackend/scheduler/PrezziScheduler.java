package com.lockstock.lockstockbackend.scheduler;

import com.lockstock.lockstockbackend.repository.TitoloRepository;
import com.lockstock.lockstockbackend.service.MercatoService;
import com.lockstock.lockstockbackend.service.QuotazioneService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PrezziScheduler {
    private final MercatoService mercatoService;
    private final TitoloRepository titoloRepository;
    private final QuotazioneService quotazioneService;
    private static final Logger log = LoggerFactory.getLogger(PrezziScheduler.class);

    public PrezziScheduler(MercatoService mercatoService, TitoloRepository titoloRepository, QuotazioneService quotazioneService){
        this.mercatoService=mercatoService;
        this.titoloRepository=titoloRepository;
        this.quotazioneService=quotazioneService;
    }

    @Scheduled(fixedDelayString = "${lockstock.scheduler.intervallo-ms}")
    public void aggiornaPrezzi(){
        if(!mercatoService.isAperto()) return;
        for(Long id : titoloRepository.findAllId()){
            try {
                quotazioneService.aggiornaPrezzo(id);
            }catch (CannotAcquireLockException e){
                log.warn("Titolo {} occupato, salta questo giro", id);
            }
        }
    }

}
