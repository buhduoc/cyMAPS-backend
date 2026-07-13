package com.cymap.ms_disponibilidad.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "disponibilidades")
@Data
public class disponibilidadModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID de la ruta es obligatorio")
    @Positive(message = "El ID de la ruta debe ser mayor que cero")
    @Column(name = "ruta_id", nullable = false, unique = true)
    private Long rutaId;

    @NotBlank(message = "El estado es obligatorio")
    @Size(min = 3, max = 255, message = "El estado debe ser entre 3 y 255 caracteres")
    @Column(nullable = false, length = 255)
    private String estado;

    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 3, max = 255, message = "El motivo debe ser entre 3 y 255 caracteres")
    @Column(nullable = false, length = 255)
    private String motivo;

    @Column(name = "ultima_actualizacion", nullable = false, length = 255)
    private String ultimaActualizacion;
}
