package co.edu.univalle.memoria.model;

/** Error al guardar, leer o validar una partida. El mensaje se puede mostrar al jugador. */
public class PartidaException extends Exception {
    private static final long serialVersionUID = 1L;

    public PartidaException(String mensaje) {
        super(mensaje);
    }

    public PartidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}