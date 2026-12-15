package co.edu.univalle.memoria.model;

/** Resultado de seleccionar un bloque; la interfaz lo usa para reaccionar. */
public enum ResultadoSeleccion {
    /** La selección no cuenta como jugada (bloque repetido, emparejado, pausa o partida terminada). */
    IGNORADA,
    /** Se volteó el primer bloque del intento. */
    PRIMER_BLOQUE,
    /** Se volteó el segundo bloque y los símbolos coinciden. */
    PAREJA,
    /** Se volteó el segundo bloque y los símbolos son distintos: hay que esperar y ocultarlos. */
    NO_COINCIDE
}
