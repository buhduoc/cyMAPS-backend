package com.cymap.ms_usuarios.repository;

import com.cymap.ms_usuarios.model.usuariosModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface usuariosRepository extends JpaRepository<usuariosModel, Long> {
    Optional<usuariosModel> findByEmail(String email);
    boolean existsByEmail(String email);
}
