package com.wasimasi.api.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Validación TB4 - Hábitos de convivencia que el anfitrión puede mostrar en su perfil.
 * Se guardan como claves en minúsculas separadas por coma (igual que las condiciones de US09).
 */
public enum HabitoConvivencia {
    NO_FUMA,
    FUMA,
    MADRUGADOR,
    NOCTURNO,
    TRANQUILO,
    SOCIABLE,
    ORDENADO,
    RECIBE_VISITAS,
    TIENE_MASCOTA,
    TRABAJA_EN_CASA,
    COCINA_SEGUIDO;

    public String clave() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<HabitoConvivencia> desdeClave(String clave) {
        if (clave == null) {
            return Optional.empty();
        }
        String normalizada = clave.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values()).filter(h -> h.name().equals(normalizada)).findFirst();
    }
}
