package co.edu.univalle.memoria.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Lógica del juego de memoria. No depende de JavaFX: la interfaz solo le avisa qué bloque
 * se seleccionó y consulta cómo debe dibujar cada uno.
 * <p>
 * Un intento son dos selecciones. Si los símbolos no coinciden, el juego queda en "pausa"
 * (ignora selecciones) hasta que la interfaz llame a {@link #ocultarPendientes()}.
 */
public class Juego {
    /** Símbolos disponibles; el nivel más grande usa los doce. */
    public static final List<String> SIMBOLOS =
            List.of("★", "◆", "●", "▲", "■", "♥", "♠", "♣", "♫", "☀", "✿", "☂");

    private static final int NINGUNO = -1;

    private final Nivel nivel;
    private final String[] simbolos;
    private final boolean[] emparejados;
    private int intentos;
    private int parejasEncontradas;

    /** Primer bloque volteado del intento en curso, o NINGUNO. */
    private int primerIndice = NINGUNO;
    /** Par que no coincidió y sigue visible durante la pausa, o NINGUNO. */
    private int pendienteA = NINGUNO;
    private int pendienteB = NINGUNO;

    private Juego(Nivel nivel, String[] simbolos, boolean[] emparejados, int intentos, int parejasEncontradas) {
        this.nivel = nivel;
        this.simbolos = simbolos;
        this.emparejados = emparejados;
        this.intentos = intentos;
        this.parejasEncontradas = parejasEncontradas;
    }

    /** Prepara una partida nueva: dos bloques por símbolo, mezclados y boca abajo. */
    public static Juego nueva(Nivel nivel) {
        return nueva(nivel, new Random());
    }

    /** Igual que {@link #nueva(Nivel)}, pero con un generador dado (útil para pruebas). */
    public static Juego nueva(Nivel nivel, Random azar) {
        Objects.requireNonNull(nivel, "nivel");
        List<String> elegidos = new ArrayList<>(SIMBOLOS);
        Collections.shuffle(elegidos, azar);
        elegidos = elegidos.subList(0, nivel.getTotalParejas());

        List<String> bloques = new ArrayList<>();
        for (String simbolo : elegidos) {
            bloques.add(simbolo);
            bloques.add(simbolo);
        }
        Collections.shuffle(bloques, azar);
        return new Juego(nivel, bloques.toArray(new String[0]), new boolean[nivel.getTotalBloques()], 0, 0);
    }

    /** Reconstruye una partida guardada con la misma distribución, parejas e intentos. */
    public static Juego desdeEstado(EstadoPartida estado) throws PartidaException {
        Objects.requireNonNull(estado, "estado");
        estado.validar();
        boolean[] emparejados = estado.getEmparejados();
        int marcados = 0;
        for (boolean emparejado : emparejados) {
            if (emparejado) {
                marcados++;
            }
        }
        return new Juego(estado.getNivel(), estado.getSimbolos(), emparejados, estado.getIntentos(), marcados / 2);
    }

    /**
     * Procesa la selección de un bloque.
     *
     * @return qué ocurrió; {@link ResultadoSeleccion#IGNORADA} si no cuenta como jugada
     */
    public ResultadoSeleccion seleccionar(int indice) {
        Objects.checkIndex(indice, simbolos.length);
        if (hayPausa() || estaTerminado() || emparejados[indice] || indice == primerIndice) {
            return ResultadoSeleccion.IGNORADA;
        }
        if (primerIndice == NINGUNO) {
            primerIndice = indice;
            return ResultadoSeleccion.PRIMER_BLOQUE;
        }

        intentos++;
        if (simbolos[primerIndice].equals(simbolos[indice])) {
            emparejados[primerIndice] = true;
            emparejados[indice] = true;
            parejasEncontradas++;
            primerIndice = NINGUNO;
            return ResultadoSeleccion.PAREJA;
        }
        pendienteA = primerIndice;
        pendienteB = indice;
        primerIndice = NINGUNO;
        return ResultadoSeleccion.NO_COINCIDE;
    }

    /** Oculta el par que no coincidió y termina la pausa. No hace nada si no hay pausa. */
    public void ocultarPendientes() {
        pendienteA = NINGUNO;
        pendienteB = NINGUNO;
    }

    public EstadoBloque getEstado(int indice) {
        Objects.checkIndex(indice, simbolos.length);
        if (emparejados[indice]) {
            return EstadoBloque.EMPAREJADO;
        }
        if (indice == primerIndice || indice == pendienteA || indice == pendienteB) {
            return EstadoBloque.VOLTEADO;
        }
        return EstadoBloque.OCULTO;
    }

    public String getSimbolo(int indice) {
        return simbolos[indice];
    }

    public Nivel getNivel() {
        return nivel;
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public int getTotalParejas() {
        return nivel.getTotalParejas();
    }

    public int getTotalBloques() {
        return simbolos.length;
    }

    public boolean estaTerminado() {
        return parejasEncontradas == nivel.getTotalParejas();
    }

    /** Hay dos bloques distintos visibles esperando a ocultarse. */
    public boolean hayPausa() {
        return pendienteA != NINGUNO;
    }

    /** Se puede guardar con la partida en curso y sin selección pendiente ni pausa. */
    public boolean puedeGuardar() {
        return !estaTerminado() && primerIndice == NINGUNO && !hayPausa();
    }

    /** Captura el estado para serializarlo. Solo es válido entre intentos. */
    public EstadoPartida aEstado() {
        if (!puedeGuardar()) {
            throw new IllegalStateException("Solo se puede guardar entre intentos con la partida en curso.");
        }
        return new EstadoPartida(nivel, simbolos, emparejados, intentos);
    }
}
