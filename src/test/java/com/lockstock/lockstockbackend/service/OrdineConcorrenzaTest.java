package com.lockstock.lockstockbackend.service;

import com.lockstock.lockstockbackend.dto.OrdineResponse;
import com.lockstock.lockstockbackend.entity.ConfigurazioneMercato;
import com.lockstock.lockstockbackend.entity.Portafoglio;
import com.lockstock.lockstockbackend.entity.Titolo;
import com.lockstock.lockstockbackend.entity.enums.StatoManuale;
import com.lockstock.lockstockbackend.entity.enums.StatoOrdine;
import com.lockstock.lockstockbackend.repository.ConfigurazioneMercatoRepository;
import com.lockstock.lockstockbackend.repository.OrdineRepository;
import com.lockstock.lockstockbackend.repository.PortafoglioRepository;
import com.lockstock.lockstockbackend.repository.PosizioneRepository;
import com.lockstock.lockstockbackend.repository.TitoloRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// 10 acquisti MARKET simultanei sulla Ferrari (2 azioni disponibili)
// NON è @Transactional: ogni thread deve avere la sua transazione e fare commit,
// quindi il test scrive davvero sul DB e alla fine rimette tutto com'era
// scheduler spento: altrimenti cambierebbe il prezzo della Ferrari durante il test
@SpringBootTest(properties = "lockstock.scheduler.attivo=false")
class OrdineConcorrenzaTest {

    private static final Long ID_FERRARI = 4L;
    private static final Long ID_PORTAFOGLIO = 1L;
    private static final int NUM_THREAD = 10;
    private static final String EMAIL_UTENTE = "mario.rossi@example.com"; // proprietario del portafoglio 1

    @Autowired private OrdineService ordineService;
    @Autowired private MercatoService mercatoService;
    @Autowired private TitoloRepository titoloRepository;
    @Autowired private PortafoglioRepository portafoglioRepository;
    @Autowired private PosizioneRepository posizioneRepository;
    @Autowired private OrdineRepository ordineRepository;
    @Autowired private ConfigurazioneMercatoRepository configurazioneMercatoRepository;

    // stato iniziale, per il ripristino
    private int quantitaIniziale;
    private BigDecimal saldoIniziale;
    private StatoManuale statoManualeIniziale;
    private final List<Long> idOrdiniCreati = new ArrayList<>();

    @BeforeEach
    void salvaStato(){
        // il test parte senza posizione Ferrari, altrimenti il ripristino la cancellerebbe
        assertTrue(posizioneRepository.findByPortafoglioIdAndTitoloId(ID_PORTAFOGLIO, ID_FERRARI).isEmpty(),
                "il portafoglio " + ID_PORTAFOGLIO + " possiede già azioni Ferrari");

        quantitaIniziale = titoloRepository.findById(ID_FERRARI).orElseThrow().getQuantitaDisponibile();
        saldoIniziale = portafoglioRepository.findById(ID_PORTAFOGLIO).orElseThrow().getSaldo();

        // mercato forzato aperto, così il test funziona anche di sera e nel weekend
        ConfigurazioneMercato conf = configurazioneMercatoRepository.findById(ConfigurazioneMercato.ID_UNICO).orElseThrow();
        statoManualeIniziale = conf.getStatoManuale();
        conf.setStatoManuale(StatoManuale.FORZATO_APERTO);
        configurazioneMercatoRepository.save(conf); // niente transazione -> serve save
    }

    @Test
    void acquistiSimultaneiNonVannoSottoZero() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(NUM_THREAD);
        CountDownLatch partenza = new CountDownLatch(1);
        List<Future<OrdineResponse>> futuri = new ArrayList<>();

        // ogni thread aspetta sul latch, poi compra 1 Ferrari
        for(int i = 0; i < NUM_THREAD; i++){
            futuri.add(pool.submit(() -> {
                // niente richiesta HTTP -> niente token: l'utente va impostato in ogni thread
                SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(EMAIL_UTENTE, null));
                partenza.await();
                return ordineService.acquista(ID_PORTAFOGLIO, ID_FERRARI, 1);
            }));
        }
        partenza.countDown(); // partono tutti insieme

        int eseguiti = 0;
        int rifiutati = 0;
        for(Future<OrdineResponse> f : futuri){
            OrdineResponse r = f.get(); // aspetta la fine del thread
            idOrdiniCreati.add(r.id());
            if(r.statoOrdine() == StatoOrdine.FILLED) eseguiti++;
            if(r.statoOrdine() == StatoOrdine.REJECTED) rifiutati++;
        }
        pool.shutdown();

        // tanti FILLED quante le azioni disponibili, tutti gli altri REJECTED
        assertEquals(quantitaIniziale, eseguiti);
        assertEquals(NUM_THREAD - quantitaIniziale, rifiutati);

        // disponibilità mai sotto zero
        Titolo ferrari = titoloRepository.findById(ID_FERRARI).orElseThrow();
        assertEquals(0, ferrari.getQuantitaDisponibile());

        // saldo scalato solo per gli eseguiti: (quotazione + commissione) per ogni azione
        BigDecimal costoUno = ferrari.getQuotazione().add(mercatoService.getCommissioneFissa());
        BigDecimal saldoAtteso = saldoIniziale.subtract(costoUno.multiply(BigDecimal.valueOf(eseguiti)));
        BigDecimal saldoFinale = portafoglioRepository.findById(ID_PORTAFOGLIO).orElseThrow().getSaldo();
        assertEquals(0, saldoAtteso.compareTo(saldoFinale), "saldo atteso " + saldoAtteso + ", trovato " + saldoFinale);

        System.out.println("TEST CONCORRENZA -> FILLED=" + eseguiti + " REJECTED=" + rifiutati + " saldo=" + saldoFinale);
    }

    @AfterEach
    void ripristina(){
        // salvaStato si è fermato prima di leggere lo stato: non c'è niente da ripristinare
        if(statoManualeIniziale == null) return;

        // prima ordini e posizione, poi titolo, portafoglio e configurazione
        ordineRepository.deleteAllById(idOrdiniCreati); // solo quelli creati dal test
        posizioneRepository.findByPortafoglioIdAndTitoloId(ID_PORTAFOGLIO, ID_FERRARI).ifPresent(posizioneRepository::delete);

        Titolo ferrari = titoloRepository.findById(ID_FERRARI).orElseThrow();
        ferrari.setQuantitaDisponibile(quantitaIniziale);
        titoloRepository.save(ferrari);

        Portafoglio portafoglio = portafoglioRepository.findById(ID_PORTAFOGLIO).orElseThrow();
        portafoglio.setSaldo(saldoIniziale);
        portafoglioRepository.save(portafoglio);

        ConfigurazioneMercato conf = configurazioneMercatoRepository.findById(ConfigurazioneMercato.ID_UNICO).orElseThrow();
        conf.setStatoManuale(statoManualeIniziale);
        configurazioneMercatoRepository.save(conf);
    }
}
