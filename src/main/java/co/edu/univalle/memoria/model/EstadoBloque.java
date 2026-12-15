package co.edu.univalle.memoria.model;

/** Cómo debe verse un bloque en un momento dado. */
public enum EstadoBloque {
    /** Boca abajo: no se ve el símbolo. */
    OCULTO,
    /** Boca arriba de forma temporal (selección pendiente o pausa). */
    VOLTEADO,
    /** Pareja encontrada: permanece visible hasta el final. */
    EMPAREJADO
}

