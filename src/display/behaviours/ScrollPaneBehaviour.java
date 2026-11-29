package display.behaviours;

import javax.swing.*;
import java.awt.Window;
import java.util.List;

public interface ScrollPaneBehaviour {

    List<String> getElementos();

    List<String> getElementosReceta() throws Exception;

    void agregar(Window ventana);

    boolean agregarAReceta(String element) throws Exception;

    void eliminarDeReceta(String element) throws Exception;

    boolean tieneCheckBox();

    default boolean isDisponible(String element) {
        throw new UnsupportedOperationException();
    }

    default void cambiarDisponibilidad(String element, boolean disponible) throws Exception {
        throw new UnsupportedOperationException();
    }

    default JComponent crearFila(String element) throws Exception {
        return new JLabel(element);
    }
}