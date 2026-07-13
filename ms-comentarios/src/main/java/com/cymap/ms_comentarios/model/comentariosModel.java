package com.cymap.ms_comentarios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "comentarios")
@Data
public class comentariosModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID de la ruta es obligatorio")
    @Positive(message = "El ID de la ruta debe ser mayor que cero")
    @Column(name = "ruta_id", nullable = false)
    private Long rutaId;

    @NotNull(message = "El ID del usuario es obligatorio")
    @Positive(message = "El ID del usuario debe ser mayor que cero")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @NotBlank(message = "El contenido es obligatorio")
    @Size(min = 3, max = 500, message = "El contenido debe tener entre 3 y 500 caracteres")
    @Column(name = "contenido", nullable = false, length = 500)
    private String contenido;
}