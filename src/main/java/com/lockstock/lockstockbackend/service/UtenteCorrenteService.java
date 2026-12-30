package com.lockstock.lockstockbackend.service;
import com.lockstock.lockstockbackend.entity.Utente;
import com.lockstock.lockstockbackend.exception.RisorsaNonTrovataException;
import com.lockstock.lockstockbackend.repository.UtenteRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtenteCorrenteService {

    private final UtenteRepository utenteRepository;

    public UtenteCorrenteService(UtenteRepository utenteRepository){
        this.utenteRepository=utenteRepository;
    }

    @Transactional(readOnly = true)
    public Utente getUtenteCorrente() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName(); // dal token
        return utenteRepository.findByEmail(email).orElseThrow(() ->
                new RisorsaNonTrovataException("Utente "+email+" non registrato in LockStock")
        );
    }

    @Transactional(readOnly = true)
    public Long getIdUtenteCorrente() {
        return getUtenteCorrente().getId();
    }
}