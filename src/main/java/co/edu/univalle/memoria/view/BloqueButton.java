package co.edu.univalle.memoria.view;

import co.edu.univalle.memoria.model.EstadoBloque;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/** Botón que dibuja un bloque: "?" si está oculto, su símbolo si está volteado o emparejado. */
public class BloqueButton extends Button {
    private static final String[] CLASES_ESTADO = {"bloque-oculto", "bloque-volteado", "bloque-emparejado"};

    private final Label simbolo = new Label("?");
    private final Label marca = new Label("✓");

    public BloqueButton() {
        getStyleClass().add("bloque");
        simbolo.getStyleClass().add("bloque-simbolo");
        marca.getStyleClass().add("bloque-marca");

        StackPane contenido = new StackPane(simbolo, marca);
        contenido.setPrefSize(72, 72);
        StackPane.setAlignment(marca, Pos.TOP_RIGHT);
        setGraphic(contenido);

        setMinSize(86, 86);
        setPrefSize(86, 86);
        setMaxSize(86, 86);
        mostrar(EstadoBloque.OCULTO, "");
    }

    /** Actualiza el aspecto del bloque según su estado. */
    public void mostrar(EstadoBloque estado, String texto) {
        getStyleClass().removeAll(CLASES_ESTADO);
        switch (estado) {
            case OCULTO -> {
                getStyleClass().add("bloque-oculto");
                simbolo.setText("?");
                marca.setVisible(false);
                setAccessibleText("Bloque oculto");
            }
            case VOLTEADO -> {
                getStyleClass().add("bloque-volteado");
                simbolo.setText(texto);
                marca.setVisible(false);
                setAccessibleText("Bloque volteado: " + texto);
            }
            case EMPAREJADO -> {
                getStyleClass().add("bloque-emparejado");
                simbolo.setText(texto);
                marca.setVisible(true);
                setAccessibleText("Bloque emparejado: " + texto);
            }
        }
    }
}
