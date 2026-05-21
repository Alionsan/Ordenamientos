package com.clase.ordenamiento;

/**
 * Enum independiente que representa los posibles criterios de ordenamiento.
 */
public enum Criterio {

    FECHA_LANZAMIENTO("Fecha de Lanzamiento"),
    RATING           ("Rating"),
    TIMES_LISTED     ("Times Listed"),
    NUMBER_OF_REVIEWS("Número de Reseñas"),
    TITULO           ("Título (A-Z)");

    private final String nombre;

    Criterio(String nombre) { this.nombre = nombre; }

    @Override
    public String toString() { return nombre; }
}