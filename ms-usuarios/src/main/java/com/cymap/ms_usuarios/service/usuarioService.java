package com.cymap.ms_usuarios.service;

import com.cymap.ms_usuarios.model.usuariosModel;
import com.cymap.ms_usuarios.repository.usuariosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class usuarioService {

    private static final Logger log = LoggerFactory.getLogger(usuarioService.class);

    private final usuariosRepository repo;
    private final PasswordEncoder passwordEncoder;

    public usuarioService(usuariosRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public usuariosModel registrar(usuariosModel usuario) {
        if (repo.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuariosModel guardado = repo.save(usuario);
        log.info("Usuario registrado con ID {}", guardado.getId());
        return guardado;
    }

    public List<usuariosModel> listar() {
        return repo.findAll();
    }

    public usuariosModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public usuariosModel actualizar(Long id, usuariosModel nuevosDatos) {
        Optional<usuariosModel> existente = repo.findById(id);
        if (existente.isEmpty()) {
            return null;
        }

        usuariosModel usuario = existente.get();
        if (!usuario.getEmail().equals(nuevosDatos.getEmail())
                && repo.existsByEmail(nuevosDatos.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        usuario.setNombre(nuevosDatos.getNombre());
        usuario.setEmail(nuevosDatos.getEmail());
        usuario.setPassword(passwordEncoder.encode(nuevosDatos.getPassword()));
        return repo.save(usuario);
    }

    public boolean eliminar(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
