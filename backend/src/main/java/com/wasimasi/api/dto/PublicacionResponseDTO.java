package com.wasimasi.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.wasimasi.api.model.EstadoPublicacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Datos de salida de una publicacion (US08 - listado, US11 - detalle). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicacionResponseDTO {
    private Long id;
    private Long anfitrionId;
    private String anfitrionNombre;
    private boolean anfitrionVerificado;

    /** Validación TB4 - ROOMIE (vive ahí y busca roomie) o PROPIETARIO (solo alquila). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String anfitrionTipo;

    /** Validación TB4 - Hábitos de convivencia del anfitrión (claves de HabitoConvivencia). */
    private List<String> anfitrionHabitos;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String anfitrionSobreMi;

    /** Validación TB4 - Indica si el anfitrión dejó un WhatsApp (sin revelar el número). */
    private boolean anfitrionTieneWhatsapp;

    /** Validación TB4 - Solo en el detalle y solo para estudiantes verificados. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String anfitrionWhatsapp;
    private String zona;
    private BigDecimal precio;
    private String descripcion;
    private List<String> fotos;
    private EstadoPublicacion estado;
    private LocalDateTime fechaPublicacion;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String titulo;

    /** US15 - Vivienda a la que pertenece la habitacion (para el chat grupal). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long viviendaId;

    /** US09 - Condiciones negociables/no negociables. */
    private Boolean mascotasPermitidas;

    private String generoPreferido; // 'M', 'F', 'Any'

    private String servicios; // Coma-separado: "agua,electricidad,wifi"

    /** US09 - Condiciones rigidas elegidas por el anfitrion. Null = publicacion anterior a US09. */
    private List<String> condicionesNoNegociables;

    /** US09 - Condiciones negociables que no coinciden con la busqueda actual (solo en resultados). */
    private List<String> condicionesNegociablesIncumplidas;

    private BigDecimal latitud;

    private BigDecimal longitud;

    /**
     * Mensaje informativo opcional, por ejemplo cuando la publicacion se
     * guarda como BORRADOR porque el anfitrion todavia no esta verificado
     * (escenario alternativo de US06).
     */
    private String advertencia;
}
