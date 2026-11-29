package display.behaviours;

import control.Controladora;
import display.behaviours.ScrollPaneBehaviour;
import display.components.Colores;
import display.components.Fuentes;
import javax.swing.*;
import display.dialogs.*;
import java.awt.*;
import java.util.List;

public class ScrollPaneIngredienteBehaviour implements ScrollPaneBehaviour {

    private final Controladora c;

    public ScrollPaneIngredienteBehaviour() {
        c = Controladora.getInstance();
    }

    @Override
    public List<String> getElementos() {
        return c.verIngredientes();
    }

    @Override
    public List<String> getElementosReceta() throws Exception {
        return c.getIngredientesReceta();
    }

    @Override
    public void agregar(Window ventana) {
        DialogCrear crear = new DialogCrearIngrediente(Colores.AZUL_NAVY, Colores.BEIGE, Colores.ROJO_MAHOGANY, Fuentes.GENERAL, ventana);
        crear.setVisible(true);
    }

    @Override
    public boolean agregarAReceta(String element) throws Exception {
        String cantidad = JOptionPane.showInputDialog("Cantidad de " + element + ":");
        if (cantidad == null) return false;
        c.agregarIngredienteAReceta(element, cantidad);
        return true;
    }

    @Override
    public void eliminarDeReceta(String element) throws Exception {
        c.eliminarIngredienteDeReceta(element);
    }

    @Override
    public boolean tieneCheckBox() {
        return true;
    }

    @Override
    public boolean isDisponible(String element) {
        return c.isIngredienteDisponible(element);
    }

    @Override
    public void cambiarDisponibilidad(String element, boolean disponible) throws Exception {
        int posicion = c.verIngredientes().indexOf(element);
        if (posicion < 0) throw new Exception("El elemento ya no existe: " + element);
        c.ingredienteCambiarDisponibilidad(posicion, disponible);
    }

    @Override
    public JComponent crearFila(String element) throws Exception {
        JPanel contenido = new JPanel(new GridLayout(1, 2));

        JLabel nombre = new JLabel(element);

        JLabel cantidad = new JLabel(
                c.getCantidadIngredienteReceta(element),
                SwingConstants.CENTER
        );

        contenido.setOpaque(false);

        contenido.add(nombre);
        contenido.add(cantidad);

        return contenido;
    }
}