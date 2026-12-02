package com.wasimasi.api.model;

/**
 * Validación TB4 - Quién ofrece la habitación. Los estudiantes entrevistados
 * pidieron distinguir a quien comparte su propio departamento (busca roomie)
 * de quien solo alquila la habitación y no vive ahí.
 */
public enum TipoAnfitrion {
    /** Vive en el departamento y busca un roomie para compartir gastos. */
    ROOMIE,
    /** Alquila la habitación, pero no vive en el departamento. */
    PROPIETARIO
}
