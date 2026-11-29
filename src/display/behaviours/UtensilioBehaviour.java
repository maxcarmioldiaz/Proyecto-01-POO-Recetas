package display.behaviours;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import javax.swing.*;
import display.dialogs.*;
import java.util.List;
import java.awt.Window;

public class UtensilioBehaviour implements ElementoBehaviour {

    private Controladora c;

    public UtensilioBehaviour() {
        c = Controladora.getInstance();
    }

    @Override
    public List<String> getElementos() {
        return c.verUtensilios();
    }

    @Override
    public boolean isDisponible(String element) {
        return c.isUtensilioDisponible(element);
    }

    @Override
    public void cambiarDisponibilidad(String element,
                                      boolean disponible) throws Exception {
        int posicion = c.verUtensilios().indexOf(element);
        if (posicion < 0) throw new Exception("El elemento ya no existe: " + element);
        c.utensilioCambiarDisponibilidad(posicion, disponible);
    }

    @Override
    public void agregar(Window ventana) {
        DialogCrear crear = new DialogCrearUtensilio(Colores.AZUL_NAVY, Colores.BEIGE, Colores.ROJO_MAHOGANY, Fuentes.GENERAL, ventana);
        crear.setVisible(true);
    }

    @Override
    public void eliminar(String element, Window ventana) {
        if (JOptionPane.showConfirmDialog(ventana, "¿Eliminar " + element + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { c.deleteUtensilio(c.verUtensilios().indexOf(element)); }
        catch (Exception ex) { JOptionPane.showMessageDialog(ventana, ex.getMessage()); }
    }

    @Override
    public void editar(String element, Window ventana) {
        String nombre = JOptionPane.showInputDialog(ventana, "Nuevo nombre", element);
        if (nombre == null) return;
        try { c.editUtensilio(c.verUtensilios().indexOf(element), nombre); }
        catch (Exception ex) { JOptionPane.showMessageDialog(ventana, ex.getMessage()); }
    }
}
