package com.cymap.ms_imagenes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Entity
@Table(name = "imagenes")
@Data
public class imagenesModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID de la ruta es obligatorio")
    @Column(name = "ruta_id", nullable = false)
    private Long rutaId;

    @NotBlank(message = "La URL de almacenamiento es obligatoria")
    @Pattern(
            regexp = "^(https?://).+",
            message = "La URL debe comenzar con http:// o https://"
    )
    @Column(name = "url_storage", nullable = false)
    private String urlStorage;

    @Min(value = 1, message = "El peso debe ser mayor que cero")
    @Column(name = "peso_kb", nullable = false)
    private int pesoKb;
}
