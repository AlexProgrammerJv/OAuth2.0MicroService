package ru.AlexProgrammer.ResourceServer.security;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import ru.AlexProgrammer.ResourceServer.entity.User;


import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


@Data
@Slf4j
@Component
public class UserPrincipal implements UserDetails {

    private Long id;
    private String username;
    private String email;
    private Collection<? extends GrantedAuthority> authorities;



    public UserPrincipal(Long id, String username, String email,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.authorities = authorities;
    }

    public UserPrincipal() {
    }

    public static UserPrincipal create(User user) {
        log.info("Получение ролей User");
        if (!Hibernate.isInitialized(user.getRoles())) {
            Hibernate.initialize(user.getRoles());
        }

        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getRoleName().name()))
                .collect(Collectors.toList());

        log.info("Создание нового UserPrincipal");
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
