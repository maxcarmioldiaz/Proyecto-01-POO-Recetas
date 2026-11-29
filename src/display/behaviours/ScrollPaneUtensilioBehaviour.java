package display.behaviours;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import javax.swing.*;
import display.dialogs.*;

import java.awt.Window;
import java.util.List;

public class ScrollPaneUtensilioBehaviour implements ScrollPaneBehaviour {

    private final Controladora c;

    public ScrollPaneUtensilioBehaviour() {
        c = Controladora.getInstance();
    }

    @Override
    public List<String> getElementos() {
        return c.verUtensilios();
    }

    @Override
    public List<String> getElementosReceta() throws Exception {
        return c.getUtensiliosReceta();
    }

    @Override
    public void agregar(Window ventana) {
        DialogCrear crear = new DialogCrearUtensilio(Colores.AZUL_NAVY, Colores.BEIGE, Colores.ROJO_MAHOGANY, Fuentes.GENERAL, ventana);
        crear.setVisible(true);
    }

    @Override
    public boolean agregarAReceta(String element) throws Exception {
        c.agregarUtensilioAReceta(element);
        return true;
    }

    @Override
    public void eliminarDeReceta(String element) throws Exception {
        c.eliminarUtensilioDeReceta(element);
    }

    @Override
    public boolean tieneCheckBox() {
        return true;
    }

    @Override
    public boolean isDisponible(String element) {
        return c.isUtensilioDisponible(element);
    }

    @Override
    public void cambiarDisponibilidad(String element, boolean disponible) throws Exception {
        int posicion = c.verUtensilios().indexOf(element);
        if (posicion < 0) throw new Exception("El elemento ya no existe: " + element);
        c.utensilioCambiarDisponibilidad(posicion, disponible);
    }
}