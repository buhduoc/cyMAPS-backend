package com.cymap.ms_geolocalizacion.Security;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private static final String SECRET_KEY = "mi_clave_secreta";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "/error".equals(request.getServletPath());
    }

    /*
     * Permite ejecutar nuevamente el filtro cuando Spring realiza
     * un despacho asíncrono, por ejemplo cuando el Controller retorna Mono.
     */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authorizationHeader.substring(7);

            Algorithm algorithm =
                    Algorithm.HMAC256(SECRET_KEY);

            JWTVerifier verifier =
                    JWT.require(algorithm).build();

            DecodedJWT decodedJWT =
                    verifier.verify(token);

            String username =
                    decodedJWT.getSubject();

            if (username == null || username.isBlank()) {
                enviarError(
                        response,
                        "El token no contiene un usuario válido"
                );
                return;
            }

            List<String> roles =
                    decodedJWT
                            .getClaim("roles")
                            .asList(String.class);

            if (roles == null || roles.isEmpty()) {
                roles = Collections.singletonList("ROLE_USER");
            }

            List<SimpleGrantedAuthority> authorities =
                    roles.stream()
                            .map(role ->
                                    role.startsWith("ROLE_")
                                            ? role
                                            : "ROLE_" + role
                            )
                            .map(SimpleGrantedAuthority::new)
                            .toList();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            authorities
                    );

            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

            filterChain.doFilter(request, response);

        } catch (Exception exception) {
            SecurityContextHolder.clearContext();

            enviarError(
                    response,
                    "Token inválido o expirado"
            );
        }
    }

    private void enviarError(
            HttpServletResponse response,
            String mensaje
    ) throws IOException {

        response.setStatus(
                HttpServletResponse.SC_UNAUTHORIZED
        );

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"estado\":401,\"mensaje\":\""
                        + mensaje
                        + "\"}"
        );
    }
}