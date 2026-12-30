package com.lockstock.lockstockbackend.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Component
public class RuoliJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final String clientId;

    public RuoliJwtConverter(@Value("${lockstock.security.client-id}") String clientId){
        this.clientId=clientId;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt){
        return new JwtAuthenticationToken(jwt, estraiRuoli(jwt), jwt.getClaimAsString("email"));
    }

    //resource_access -> lockstock-frontend -> roles
    private Collection<GrantedAuthority> estraiRuoli(Jwt jwt){
        Map<String, Object> accessi = jwt.getClaimAsMap("resource_access");
        if(accessi==null || !(accessi.get(clientId) instanceof Map<?,?> client)) return List.of();
        if(!(client.get("roles") instanceof Collection<?> ruoli)) return List.of();
        return ruoli.stream().map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_"+r)).toList();
    }

}
