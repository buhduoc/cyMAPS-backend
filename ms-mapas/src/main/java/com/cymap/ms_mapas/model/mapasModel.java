package com.cymap.ms_mapas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "mapas")
@Data
public class mapasModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la capa es obligatorio")
    @Size(
            min = 3,
            max = 100,
            message = "El nombre de la capa debe tener entre 3 y 100 caracteres"
    )
    @Column(name = "nombre_capa", nullable = false)
    private String nombreCapa;

    @NotBlank(message = "El proveedor es obligatorio")
    @Size(
            min = 2,
            max = 100,
            message = "El proveedor debe tener entre 2 y 100 caracteres"
    )
    @Column(nullable = false)
    private String proveedor;

    @Column(nullable = false)
    private boolean activo;
}
