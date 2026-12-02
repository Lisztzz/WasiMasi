package com.wasimasi.api.dto;

import com.wasimasi.api.model.TipoAnfitrion;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Validación TB4 - Perfil de convivencia del anfitrión (entrada y salida de
 * GET/PUT /usuarios/me/perfil-anfitrion). Todos los campos son opcionales.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilAnfitrionDTO {

    private TipoAnfitrion tipoAnfitrion;

    @Size(max = 8, message = "Elige como máximo 8 hábitos")
    private List<String> habitos;

    @Size(max = 300, message = "La presentación admite hasta 300 caracteres")
    private String sobreMi;

    /** Celular peruano de 9 dígitos que empieza en 9; vacío para no mostrarlo. */
    @Pattern(regexp = "^$|^9\\d{8}$", message = "El WhatsApp debe ser un celular de 9 dígitos que empiece en 9")
    private String whatsapp;
}
