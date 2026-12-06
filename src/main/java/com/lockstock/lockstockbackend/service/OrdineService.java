package com.lockstock.lockstockbackend.service;

import com.lockstock.lockstockbackend.dto.OrdineRequest;
import com.lockstock.lockstockbackend.dto.OrdineResponse;
import com.lockstock.lockstockbackend.entity.Ordine;
import com.lockstock.lockstockbackend.entity.Portafoglio;
import com.lockstock.lockstockbackend.entity.Posizione;
import com.lockstock.lockstockbackend.entity.Titolo;
import com.lockstock.lockstockbackend.entity.enums.StatoOrdine;
import com.lockstock.lockstockbackend.entity.enums.TipoOperazione;
import com.lockstock.lockstockbackend.entity.enums.TipoOrdine;
import com.lockstock.lockstockbackend.exception.OrdineNonAnnullabileException;
import com.lockstock.lockstockbackend.exception.OrdineNonValidoException;
import com.lockstock.lockstockbackend.exception.RisorsaNonTrovataException;
import com.lockstock.lockstockbackend.repository.OrdineRepository;
import com.lockstock.lockstockbackend.repository.PortafoglioRepository;
import com.lockstock.lockstockbackend.repository.PosizioneRepository;
import com.lockstock.lockstockbackend.repository.TitoloRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OrdineService {

    final private TitoloRepository titoloRepository;
    final private PortafoglioRepository portafoglioRepository;
    final private PosizioneRepository posizioneRepository;
    final private OrdineRepository ordineRepository;
    final private MercatoService mercatoService;
    final private UtenteCorrenteService utenteCorrenteService;

    public OrdineService(TitoloRepository titoloRepository, PortafoglioRepository portafoglioRepository, PosizioneRepository posizioneRepository, OrdineRepository ordineRepository, MercatoService mercatoService, UtenteCorrenteService utenteCorrenteService){
        this.titoloRepository=titoloRepository;
        this.portafoglioRepository=portafoglioRepository;
        this.posizioneRepository=posizioneRepository;
        this.ordineRepository=ordineRepository;
        this.mercatoService=mercatoService;
        this.utenteCorrenteService=utenteCorrenteService;
    }

    // acquisto MARKET BUY, tutto in una transazione
    @Transactional
    public OrdineResponse acquista(Long idPortafoglio, Long idTitolo, int quantita) {
        //valida input
        validaQuantita(quantita);

        //LOCK sul Titolo
        Titolo titolo = bloccaTitolo(idTitolo);

        // LOCK Portafoglio + controlo proprietà
        Portafoglio portafoglio=bloccaPortafoglio(idPortafoglio);

        //PENDING
        Ordine ordine = new Ordine(portafoglio, titolo, TipoOperazione.BUY, TipoOrdine.MARKET, quantita, null);

        //controlli secondari dopo il LOCK, rifiuta con REJECTED
        if(!mercatoService.isAperto()){
            return rifiuta(ordine, mercatoService.motivoChiusura());
        }
        return eseguiOrdine(ordine, titolo, portafoglio);
    }

    private OrdineResponse eseguiOrdine(Ordine ordine, Titolo titolo, Portafoglio portafoglio){
        int quanita = ordine.getQuantitaRichiesta();
        if(titolo.getQuantitaDisponibile() < quanita){
            return rifiuta(ordine, "Quantità non disponibile: richiesti "+quanita+ " titoli disponibili "+titolo.getQuantitaDisponibile());
        }
        BigDecimal quotazione = titolo.getQuotazione();
        BigDecimal commissioni = mercatoService.getCommissioneFissa();
        BigDecimal totale = quotazione.multiply(BigDecimal.valueOf(quanita)).add(commissioni);
        if(portafoglio.getSaldo().compareTo(totale)<0){
            return rifiuta(ordine, "Saldo insufficiente: servono "+ totale+ "€, disponibili "+portafoglio.getSaldo()+"€");
        }

        //update automatico al commit
        titolo.setQuantitaDisponibile(titolo.getQuantitaDisponibile()-quanita);
        portafoglio.setSaldo(portafoglio.getSaldo().subtract(totale));
        aggiornaPosizione(portafoglio, titolo, quanita, quotazione);

        //ordine FILLED salvato
        ordine.setStato(StatoOrdine.FILLED);
        ordine.setPrezzoMedioEseguito(quotazione);
        ordine.setCommissioni(commissioni);
        ordine.setDataEsecuzione(LocalDateTime.now());
        return toResponse(ordineRepository.save(ordine));
    }

    private OrdineResponse eseguiVendita(Ordine ordine, Titolo titolo, Portafoglio portafoglio){
        int quantita = ordine.getQuantitaRichiesta();
        Long idPortafoglio=portafoglio.getId();
        Long idTitolo=titolo.getId();

        Optional<Posizione> esistente = posizioneRepository.findByPortafoglioIdAndTitoloId(idPortafoglio, idTitolo);
        int posseduti = esistente.map(Posizione::getQuantitaTotale).orElse(0);
        if(posseduti<quantita){
            return rifiuta(ordine,"Non possiedi abbastanza titoli: vuoi vendere "+ quantita + ", ne hai "+ posseduti);
        }
        BigDecimal quotazione = titolo.getQuotazione();
        BigDecimal commissioni = mercatoService.getCommissioneFissa();
        BigDecimal saldoVendita = quotazione.multiply(BigDecimal.valueOf(quantita)).subtract(commissioni);

        if(portafoglio.getSaldo().add(saldoVendita).compareTo(BigDecimal.ZERO) < 0){
            return rifiuta(ordine, "Saldo insufficiente per pagare le commissioni");
        }

        titolo.setQuantitaDisponibile(titolo.getQuantitaDisponibile() + quantita);
        portafoglio.setSaldo(portafoglio.getSaldo().add(saldoVendita));
        Posizione pos = esistente.get();
        int rimasti = posseduti-quantita;
        if (rimasti == 0) {
            posizioneRepository.delete(pos);
        }else{
            pos.setQuantitaTotale(rimasti);
        }

        ordine.setStato(StatoOrdine.FILLED);
        ordine.setPrezzoMedioEseguito(quotazione);
        ordine.setCommissioni(commissioni);
        ordine.setDataEsecuzione(LocalDateTime.now());
        return toResponse(ordineRepository.save(ordine));

    }

    //vendita
    @Transactional
    public OrdineResponse vendi(Long idPortafoglio, Long idTitolo, int quantita){
        validaQuantita(quantita);

        Titolo titolo = bloccaTitolo(idTitolo);
        Portafoglio portafoglio= bloccaPortafoglio(idPortafoglio);

        Ordine ordineVenduto = new Ordine(portafoglio, titolo, TipoOperazione.SELL, TipoOrdine.MARKET, quantita, null);

        if(!mercatoService.isAperto()){
            return rifiuta(ordineVenduto, mercatoService.motivoChiusura());
        }
        return eseguiVendita(ordineVenduto, titolo, portafoglio);
    }

    @Transactional
    public OrdineResponse inserisciLimit(Long idportafoglio, Long idTitolo, TipoOperazione tipoOperazione, int quantita, BigDecimal prezzoLimite){
        validaQuantita(quantita);
        if(prezzoLimite==null || prezzoLimite.compareTo(BigDecimal.ZERO)<=0){
            throw new OrdineNonValidoException("il prezzo limte deve essere maggiore di zero");
        }
        Titolo titolo = bloccaTitolo(idTitolo);
        Portafoglio portafoglio = bloccaPortafoglio(idportafoglio);
        Ordine ordineLimit = new Ordine (portafoglio, titolo, tipoOperazione, TipoOrdine.LIMIT, quantita, prezzoLimite);

        if(!mercatoService.isAperto()){
            return rifiuta(ordineLimit, mercatoService.motivoChiusura());
        }
        if(tipoOperazione==TipoOperazione.BUY && titolo.getQuotazione().compareTo(prezzoLimite)<=0){ // BUY
            return eseguiOrdine(ordineLimit, titolo, portafoglio);
        }
        if(tipoOperazione==TipoOperazione.SELL && titolo.getQuotazione().compareTo(prezzoLimite)>=0){ // SELL
            return eseguiVendita(ordineLimit, titolo, portafoglio);
        }
        return toResponse(ordineRepository.save(ordineLimit));
    }

    //annulla
    @Transactional
    public OrdineResponse annulla(Long idOrdine){
        Ordine ordine = ordineRepository.findByIdPerAggiornamento(idOrdine).orElseThrow(
                () -> new RisorsaNonTrovataException("Ordine: "+idOrdine+" non trovata")
        );

        Long idUtente = utenteCorrenteService.getIdUtenteCorrente();
        if(!ordine.getPortafoglio().getUtente().getId().equals(idUtente)){
            throw new RisorsaNonTrovataException("Ordine "+idOrdine+" non trovata");
        }

        //rincontrollo dopo il LOCk
        switch (ordine.getStato()){
            case PENDING -> {}
            case FILLED -> throw new OrdineNonAnnullabileException("L'ordine è stato già eseguita");
            case CANCELLED -> throw new OrdineNonAnnullabileException("L'ordine è stata già annullata");
            case REJECTED -> throw new OrdineNonAnnullabileException("L'ordine è stata già rifiutata");
        }

        ordine.setStato(StatoOrdine.CANCELLED);
        return toResponse(ordine);
    }

    @Transactional
    public OrdineResponse inserisci(Long idPortafoglio, OrdineRequest richiesta){
        OrdineRequest r = richiesta;
        if(r.idTitolo() == null || r.tipoOperazione() == null || r.tipoOrdine() == null || r.quantita() == null ){
            throw new OrdineNonValidoException("titolo, tipo di operazione, tipo di ordine e quantità sono obbligatori");
        }
        return switch (r.tipoOrdine()) {
            case MARKET -> (r.tipoOperazione() == TipoOperazione.BUY) ? acquista(idPortafoglio, r.idTitolo(), r.quantita()) : vendi(idPortafoglio, r.idTitolo(), r.quantita());
            case LIMIT -> inserisciLimit(idPortafoglio, r.idTitolo(), r.tipoOperazione(), r.quantita(), r.prezzoLimite());
        };
    }

    @Transactional(readOnly = true)
    public Page<OrdineResponse> getMieiOrdini(StatoOrdine stato, Pageable pageable){
        Long idUtente = utenteCorrenteService.getIdUtenteCorrente();
        return ordineRepository.findOrdiniUtente(idUtente, stato, pageable).map(this::toResponse);
    }

    @Transactional
    public Optional<OrdineResponse> eseguiLimit(Long idOrdine, Long idTitolo){
        Long idPortafoglio = ordineRepository.findIdPortafoglio(idOrdine).orElse(null);
        if(idPortafoglio == null){
            return Optional.empty();
        }
        Titolo titolo = bloccaTitolo(idTitolo);
        Portafoglio portafoglio = portafoglioRepository.findByIdPerAggiornamento(idPortafoglio).orElse(null);
        Ordine ordine = ordineRepository.findByIdPerAggiornamento(idOrdine).orElse(null);

        if(portafoglio == null || ordine == null){
            return Optional.empty();
        }
        if(ordine.getStato() != StatoOrdine.PENDING) return Optional.empty();
        if(!mercatoService.isAperto()) return Optional.empty();
        if(ordine.getTipoOperazione()==TipoOperazione.BUY && titolo.getQuotazione().compareTo(ordine.getPrezzoLimite())<=0){
            return Optional.of(eseguiOrdine(ordine, titolo, portafoglio));
        }
        if(ordine.getTipoOperazione()==TipoOperazione.SELL && titolo.getQuotazione().compareTo(ordine.getPrezzoLimite())>=0){
            return Optional.of(eseguiVendita(ordine, titolo, portafoglio));
        }
        return Optional.empty();
    }

    private void validaQuantita(int quantita){
        if(quantita <= 0 ) throw new OrdineNonValidoException("la quantità deve essere maggiore di zero");
    }

    private Titolo bloccaTitolo(Long idTitolo){
        return titoloRepository.findByIdPerAggiornamento(idTitolo).orElseThrow(
                () -> new RisorsaNonTrovataException("Titolo: "+idTitolo+" non trovato")
        );
    }

    private Portafoglio bloccaPortafoglio(Long idPortafoglio){
        Long idUtente = utenteCorrenteService.getIdUtenteCorrente();
        return portafoglioRepository.findByIdAndUtenteIdPerAggiornamento(idPortafoglio, idUtente).orElseThrow(
                () -> new RisorsaNonTrovataException("Portafoglio: "+idPortafoglio+" non trovato")
        );
    }

    //riufiuta + motivo
    private OrdineResponse rifiuta(Ordine ordine, String motivo){
        ordine.setStato(StatoOrdine.REJECTED);
        ordine.setMotivoRifiuto(motivo);
        return toResponse(ordineRepository.save(ordine));
    }

    //posizione nuova
    private void aggiornaPosizione(Portafoglio portafoglio, Titolo titolo, int quantita, BigDecimal prezzo){
        Optional<Posizione> esistente = posizioneRepository.findByPortafoglioIdAndTitoloId(portafoglio.getId(), titolo.getId());
        if (esistente.isEmpty()){
           posizioneRepository.save(new Posizione(portafoglio, titolo, quantita, prezzo));
           return;
        }
        Posizione pos = esistente.get();
        int nuovaQta = pos.getQuantitaTotale()+quantita;
        BigDecimal nuovoPMC = pos.getPrezzoMedioCarico().multiply(BigDecimal.valueOf(pos.getQuantitaTotale())).add(prezzo.multiply(BigDecimal.valueOf(quantita))).divide(BigDecimal.valueOf(nuovaQta),2, RoundingMode.HALF_UP);
        pos.setQuantitaTotale(nuovaQta);
        pos.setPrezzoMedioCarico(nuovoPMC);
    }

    private OrdineResponse toResponse(Ordine o){
        Titolo t = o.getTitolo();
        return new OrdineResponse(o.getId(), t.getId(), t.getTicker(), o.getTipoOperazione(), o.getTipoOrdine(), o.getStato(), o.getQuantitaRichiesta(), o.getPrezzoLimite(), o.getPrezzoMedioEseguito(), o.getCommissioni(), o.getMotivoRifiuto(), o.getDataInserimento(), o.getDataEsecuzione());
    }
}
