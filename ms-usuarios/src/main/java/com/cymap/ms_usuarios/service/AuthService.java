package com.cymap.ms_usuarios.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.cymap.ms_usuarios.DTO.LoginJWTDTO;
import com.cymap.ms_usuarios.DTO.ResponseDTO;
import com.cymap.ms_usuarios.model.usuariosModel;
import com.cymap.ms_usuarios.repository.usuariosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String SECRET_KEY = "mi_clave_secreta";

    private final usuariosRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(usuariosRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseDTO login(LoginJWTDTO login) {
        usuariosModel usuario = repository.findByEmail(login.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(login.getPassword(), usuario.getPassword())) {
            throw new BadCredentialsException("Correo o contraseña incorrectos");
        }

        Instant ahora = Instant.now();
        String token = JWT.create()
                .withSubject(usuario.getEmail())
                .withClaim("usuarioId", usuario.getId())
                .withClaim("nombre", usuario.getNombre())
                .withClaim("roles", List.of("ROLE_USER"))
                .withIssuedAt(Date.from(ahora))
                .withExpiresAt(Date.from(ahora.plus(24, ChronoUnit.HOURS)))
                .sign(Algorithm.HMAC256(SECRET_KEY));

        log.info("Inicio de sesión correcto para {}", usuario.getEmail());
        return new ResponseDTO(token, "Bearer", usuario.getId(), usuario.getNombre());
    }
}
