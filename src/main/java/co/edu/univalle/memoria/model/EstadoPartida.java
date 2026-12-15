package co.edu.univalle.memoria.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Estado de una partida listo para serializar: es lo que se escribe en el archivo binario.
 * <p>
 * Guarda el nivel, el símbolo de cada bloque en su posición, cuáles bloques ya están
 * emparejados y el número de intentos. No guarda selecciones pendientes porque solo
 * se puede guardar entre intentos.
 */
public class EstadoPartida implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Nivel nivel;
    private final String[] simbolos;
    private final boolean[] emparejados;
    private final int intentos;

    public EstadoPartida(Nivel nivel, String[] simbolos, boolean[] emparejados, int intentos) {
        this.nivel = nivel;
        this.simbolos = simbolos == null ? null : simbolos.clone();
        this.emparejados = emparejados == null ? null : emparejados.clone();
        this.intentos = intentos;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public String[] getSimbolos() {
        return simbolos.clone();
    }

    public boolean[] getEmparejados() {
        return emparejados.clone();
    }

    public int getIntentos() {
        return intentos;
    }

    /**
     * Comprueba que el estado sea coherente. Un archivo puede tener el tipo correcto y aun así
     * estar alterado, por eso se valida siempre antes de reconstruir el tablero.
     *
     * @throws PartidaException si algún dato no tiene sentido para una partida en curso
     */
    public void validar() throws PartidaException {
        if (nivel == null) {
            throw new PartidaException("La partida guardada no indica el nivel.");
        }
        if (simbolos == null || emparejados == null) {
            throw new PartidaException("La partida guardada está incompleta.");
        }
        int total = nivel.getTotalBloques();
        if (simbolos.length != total || emparejados.length != total) {
            throw new PartidaException("El tablero guardado no coincide con el nivel " + nivel + ".");
        }

        Map<String, List<Integer>> posiciones = new HashMap<>();
        for (int i = 0; i < total; i++) {
            String simbolo = simbolos[i];
            if (simbolo == null || simbolo.isBlank()) {
                throw new PartidaException("La partida guardada tiene un bloque sin símbolo.");
            }
            posiciones.computeIfAbsent(simbolo, s -> new ArrayList<>()).add(i);
        }
        if (posiciones.size() != nivel.getTotalParejas()) {
            throw new PartidaException("Los símbolos guardados no forman las parejas del nivel " + nivel + ".");
        }

        int parejas = 0;
        for (List<Integer> par : posiciones.values()) {
            if (par.size() != 2) {
                throw new PartidaException("Cada símbolo debe aparecer exactamente dos veces.");
            }
            boolean primero = emparejados[par.get(0)];
            boolean segundo = emparejados[par.get(1)];
            if (primero != segundo) {
                throw new PartidaException("Hay una pareja marcada a medias en la partida guardada.");
            }
            if (primero) {
                parejas++;
            }
        }
        if (parejas == nivel.getTotalParejas()) {
            throw new PartidaException("La partida guardada ya estaba terminada.");
        }
        if (intentos < parejas) {
            throw new PartidaException("El número de intentos guardado no es válido.");
        }
    }
}
