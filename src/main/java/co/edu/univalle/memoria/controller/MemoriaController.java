package co.edu.univalle.memoria.controller;

import co.edu.univalle.memoria.model.Juego;
import co.edu.univalle.memoria.model.Nivel;
import co.edu.univalle.memoria.model.PartidaException;
import co.edu.univalle.memoria.model.ResultadoSeleccion;
import co.edu.univalle.memoria.model.SinPartidaGuardadaException;
import co.edu.univalle.memoria.persistence.PartidaRepositorio;
import co.edu.univalle.memoria.view.BloqueButton;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de la ventana principal: traduce los eventos de la interfaz en llamadas al
 * modelo ({@link Juego}) y la persistencia ({@link PartidaRepositorio}), y actualiza la vista.
 * Las reglas del juego viven en el modelo; aquí solo se coordina.
 */
public class MemoriaController {
    private static final Duration PAUSA_NO_COINCIDE = Duration.seconds(1);
    private static final String MSG_PRIMER_BLOQUE = "Selecciona el primer bloque.";

    @FXML private ComboBox<Nivel> cbNivel;
    @FXML private Button btnNueva;
    @FXML private Button btnGuardar;
    @FXML private Button btnContinuar;
    @FXML private Label lblNivel;
    @FXML private Label lblIntentos;
    @FXML private Label lblParejas;
    @FXML private Label lblMensaje;
    @FXML private GridPane gridTablero;

    private final PartidaRepositorio repositorio;
    private final List<BloqueButton> botones = new ArrayList<>();
    private Juego juego;
    private PauseTransition pausa;

    /** Constructor que usa FXMLLoader. */
    public MemoriaController() {
        this(new PartidaRepositorio());
    }

    public MemoriaController(PartidaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        cbNivel.getItems().setAll(Nivel.values());
        cbNivel.setValue(Nivel.FACIL);
        lblMensaje.setText("Elige un nivel y pulsa «Nueva partida», o continúa la partida guardada.");
        refrescar();
    }

    // ------------------------------------------------------------------ eventos de la barra

    @FXML
    private void onNuevaPartida() {
        Nivel nivel = cbNivel.getValue();
        if (nivel == null) {
            nivel = Nivel.FACIL;
            cbNivel.setValue(nivel);
        }
        iniciar(Juego.nueva(nivel), "Nueva partida. " + MSG_PRIMER_BLOQUE);
    }

    @FXML
    private void onGuardarPartida() {
        if (juego == null || !juego.puedeGuardar()) {
            return;
        }
        try {
            repositorio.guardar(juego.aEstado());
            lblMensaje.setText("Partida guardada. Puedes cerrar la aplicación y continuar después.");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Partida guardada",
                    "La partida se guardó correctamente.");
        } catch (PartidaException e) {
            lblMensaje.setText("No se guardó la partida. Puedes seguir jugando o iniciar una partida nueva.");
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void onContinuarPartida() {
        try {
            Juego recuperado = Juego.desdeEstado(repositorio.cargar());
            cbNivel.setValue(recuperado.getNivel());
            iniciar(recuperado, "Partida recuperada. " + MSG_PRIMER_BLOQUE);
        } catch (SinPartidaGuardadaException e) {
            lblMensaje.setText(e.getMessage() + ". Pulsa «Nueva partida» para empezar.");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Continuar partida", e.getMessage());
        } catch (PartidaException e) {
            lblMensaje.setText("No se pudo continuar. Puedes iniciar una partida nueva.");
            mostrarAlerta(Alert.AlertType.ERROR, "Error al continuar", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ eventos del tablero

    private void onBloque(int indice) {
        if (juego == null) {
            return;
        }
        ResultadoSeleccion resultado = juego.seleccionar(indice);
        if (resultado == ResultadoSeleccion.IGNORADA) {
            return;
        }

        switch (resultado) {
            case PRIMER_BLOQUE -> lblMensaje.setText("Selecciona el segundo bloque.");
            case PAREJA -> lblMensaje.setText("¡Pareja encontrada! " + MSG_PRIMER_BLOQUE);
            case NO_COINCIDE -> {
                lblMensaje.setText("No coinciden. Se ocultarán en un segundo…");
                programarOcultamiento();
            }
            default -> { }
        }
        refrescar();

        if (juego.estaTerminado()) {
            String logro = "¡Lo lograste! Encontraste todas las parejas en " + juego.getIntentos() + " intentos.";
            lblMensaje.setText(logro);
            Platform.runLater(() -> mostrarAlerta(Alert.AlertType.INFORMATION, "¡Partida completada!", logro));
        }
    }

    /** Tras un segundo, oculta el par que no coincidió; mientras tanto el modelo ignora los clics. */
    private void programarOcultamiento() {
        detenerPausa();
        pausa = new PauseTransition(PAUSA_NO_COINCIDE);
        pausa.setOnFinished(evento -> {
            juego.ocultarPendientes();
            lblMensaje.setText(MSG_PRIMER_BLOQUE);
            refrescar();
        });
        pausa.play();
    }

    private void detenerPausa() {
        if (pausa != null) {
            pausa.stop();
            pausa = null;
        }
    }

    // ------------------------------------------------------------------ vista

    private void iniciar(Juego nuevoJuego, String mensaje) {
        detenerPausa();
        juego = nuevoJuego;
        construirTablero();
        lblMensaje.setText(mensaje);
        refrescar();
    }

    private void construirTablero() {
        gridTablero.getChildren().clear();
        botones.clear();
        Nivel nivel = juego.getNivel();
        for (int i = 0; i < nivel.getTotalBloques(); i++) {
            final int indice = i;
            BloqueButton boton = new BloqueButton();
            boton.setOnAction(evento -> onBloque(indice));
            botones.add(boton);
            gridTablero.add(boton, i % nivel.getColumnas(), i / nivel.getColumnas());
        }
    }

    private void refrescar() {
        boolean hayJuego = juego != null;
        lblNivel.setText("Nivel actual · " + (hayJuego ? juego.getNivel() : "—"));
        lblIntentos.setText("Intentos · " + (hayJuego ? juego.getIntentos() : 0));
        lblParejas.setText("Parejas · "
                + (hayJuego ? juego.getParejasEncontradas() + " de " + juego.getTotalParejas() : "0 de 0"));
        if (hayJuego) {
            for (int i = 0; i < botones.size(); i++) {
                botones.get(i).mostrar(juego.getEstado(i), juego.getSimbolo(i));
            }
        }
        btnGuardar.setDisable(!hayJuego || !juego.puedeGuardar());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String texto) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
}
