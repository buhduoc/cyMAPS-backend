package com.cymap.ms_mapas.service;

import java.util.List;
import java.util.Optional;

import com.cymap.ms_mapas.model.mapasModel;
import com.cymap.ms_mapas.repository.mapasRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class mapasService {

    private static final Logger log =
            LoggerFactory.getLogger(mapasService.class);

    private final mapasRepository repo;

    public mapasService(mapasRepository repo) {
        this.repo = repo;
    }

    public mapasModel registrar(mapasModel mapa) {

        mapasModel guardado = repo.save(mapa);

        log.info("Mapa guardado con ID {}", guardado.getId());

        return guardado;
    }

    public List<mapasModel> listar() {
        return repo.findAll();
    }

    public mapasModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public mapasModel actualizar(
            Long id,
            mapasModel nuevosDatos) {

        Optional<mapasModel> existente = repo.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        mapasModel mapa = existente.get();

        mapa.setNombreCapa(nuevosDatos.getNombreCapa());
        mapa.setProveedor(nuevosDatos.getProveedor());
        mapa.setActivo(nuevosDatos.isActivo());

        mapasModel actualizado = repo.save(mapa);

        log.info("Mapa actualizado con ID {}", actualizado.getId());

        return actualizado;
    }

    public boolean eliminar(Long id) {

        if (!repo.existsById(id)) {
            return false;
        }

        repo.deleteById(id);

        log.info("Mapa eliminado con ID {}", id);

        return true;
    }
}
