package co.edu.univalle.memoria.model;

/**
 * Niveles de dificultad del juego. Cada nivel define el tamaño del tablero
 * (filas x columnas); hay dos bloques por cada símbolo.
 */
public enum Nivel {
    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String etiqueta;
    private final int filas;
    private final int columnas;

    Nivel(String etiqueta, int filas, int columnas) {
        this.etiqueta = etiqueta;
        this.filas = filas;
        this.columnas = columnas;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getTotalBloques() {
        return filas * columnas;
    }

    public int getTotalParejas() {
        return getTotalBloques() / 2;
    }

    /** Texto que se muestra en la interfaz (por ejemplo, en el ComboBox). */
    @Override
    public String toString() {
        return etiqueta;
    }
}
