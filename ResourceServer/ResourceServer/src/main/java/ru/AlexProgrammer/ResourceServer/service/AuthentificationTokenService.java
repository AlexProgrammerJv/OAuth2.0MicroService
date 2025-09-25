package ru.AlexProgrammer.ResourceServer.service;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class AuthentificationTokenService extends AbstractAuthenticationToken {

    private final String serviceId;
    private final String apiKey;

    public AuthentificationTokenService(String serviceId, String apiKey,
                                 Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.serviceId = serviceId;
        this.apiKey = apiKey;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return apiKey;
    }

    @Override
    public Object getPrincipal() {
        return serviceId;
    }
}
