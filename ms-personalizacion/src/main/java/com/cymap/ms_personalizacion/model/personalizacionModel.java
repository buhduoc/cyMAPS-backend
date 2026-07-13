package com.cymap.ms_personalizacion.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "personalizaciones")
@Data
public class personalizacionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID del usuario es obligatorio")
    @Positive(message = "El ID del usuario debe ser mayor que cero")
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @NotBlank(message = "El color de la ruta es obligatorio")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener formato hexadecimal, por ejemplo #FF5733")
    @Column(name = "color_ruta_hex", nullable = false, length = 7)
    private String colorRutaHex;

    @Column(name = "modo_oscuro", nullable = false)
    private boolean modoOscuro;

    @NotBlank(message = "La vista de mapa por defecto es obligatoria")
    @Size(max = 50, message = "La vista de mapa no puede superar los 50 caracteres")
    @Column(name = "vista_mapa_defecto", nullable = false, length = 50)
    private String vistaMapaDefecto;
}
