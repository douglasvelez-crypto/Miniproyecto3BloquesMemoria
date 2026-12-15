package co.edu.univalle.memoria.model;

/** Se intentó continuar, pero todavía no existe un archivo de partida guardada. */
public class SinPartidaGuardadaException extends PartidaException {
    private static final long serialVersionUID = 1L;

    public SinPartidaGuardadaException() {
        super("No hay una partida guardada");
    }
}
