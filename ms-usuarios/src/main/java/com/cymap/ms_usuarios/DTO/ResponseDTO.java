package com.cymap.ms_usuarios.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseDTO {
    private String token;
    private String tipo;
    private Long usuarioId;
    private String nombre;
}
