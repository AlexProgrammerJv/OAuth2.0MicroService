package ru.AlexProgrammer.ResourceServer.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.AlexProgrammer.ResourceServer.service.AuthentificationTokenService;
import ru.AlexProgrammer.ResourceServer.service.JWTokenService;
import ru.AlexProgrammer.ResourceServer.service.UserDetailsServiceImpl;


import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JWTokenService jwtTokenService;
    private final UserDetailsServiceImpl userDetailsServiceImpl;

    @Autowired
    public JWTAuthenticationFilter(JWTokenService jwtTokenService,
                                   UserDetailsServiceImpl userDetailsServiceImpl) {
        this.jwtTokenService = jwtTokenService;
        this.userDetailsServiceImpl = userDetailsServiceImpl;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String path = request.getServletPath();
            String jwt = parseJwt(request);

            if (jwt != null && jwtTokenService.validateToken(jwt)) {

                log.info("Провека пути запроса -> {}", path);

                if (path.equals("/api/resource/adduser")) {
                    createAuthentication(request, jwt);
                }else {
                    createFullAuthentication(request, jwt);
                }
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        } catch (Exception e) {
            log.error("Ошибка при обработке JWT токена", e);
        }
        log.info("Успешная обработка запроса");
        filterChain.doFilter(request, response);
    }

    private void createFullAuthentication(HttpServletRequest request, String jwt) {
        Long userId = jwtTokenService.getUserIdFromJWT(jwt);
        UserDetails userDetails = userDetailsServiceImpl.loadUserById(userId);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private void createAuthentication(HttpServletRequest request, String jwt){
        Authentication authentication = new AuthentificationTokenService(
                jwt,
                request.getServletPath(),
                Arrays.asList(new SimpleGrantedAuthority(request.getMethod()))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private String parseJwt(HttpServletRequest request) {
        log.info("Извлечение JWT из заголовка");
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            log.info("JWT успешно извлечен!");
            return headerAuth.substring(7);
        }
        log.error("Error: JWT в заголовке отсутствует!");
        return null;
    }
}
