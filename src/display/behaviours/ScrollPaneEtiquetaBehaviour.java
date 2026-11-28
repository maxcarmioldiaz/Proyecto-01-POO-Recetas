package display.behaviours;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import javax.swing.*;
import display.dialogs.*;

import java.awt.Window;
import java.util.List;

public class ScrollPaneEtiquetaBehaviour implements ScrollPaneBehaviour {

    private final Controladora c;

    public ScrollPaneEtiquetaBehaviour() {
        c = Controladora.getInstance();
    }

    @Override
    public List<String> getElementos() {
        return c.verEtiquetas();
    }

    @Override
    public List<String> getElementosReceta() throws Exception {
        return c.getEtiquetasReceta();
    }

    @Override
    public void agregar(Window ventana) {
        DialogCrear crear = new DialogCrearEtiqueta(Colores.AZUL_NAVY, Colores.BEIGE, Colores.ROJO_MAHOGANY, Fuentes.GENERAL, ventana);
        crear.setVisible(true);
    }

    @Override
    public boolean agregarAReceta(String element) throws Exception {
        c.agregarEtiquetaAReceta(element);
        return true;
    }

    @Override
    public void eliminarDeReceta(String element) throws Exception {
        c.eliminarEtiquetaDeReceta(element);
    }

    @Override
    public boolean tieneCheckBox() {
        return false;
    }
}