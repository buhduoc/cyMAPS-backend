package com.cymap.ms_rutas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Entity
@Table(name = "rutas")
@Data
public class rutasModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 255, message = "El nombre debe cumplir 3 y 255 caracteres")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El tipo es obligatorio")
    @Size(min = 3, max = 255, message = "El tipo debe cumplir entre 3 y 255 caracteres")
    @Column(nullable = false)
    private String tipo;

    @NotNull(message = "El ID de usuario es obligatorio")
    @Positive(message = "El ID de usuario debe ser mayor que cero")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
}
