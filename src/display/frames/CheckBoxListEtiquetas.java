package display.frames;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import logic.Etiqueta;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.awt.event.ActionListener;

public class CheckBoxListEtiquetas extends JPanel {
    private Controladora controladora;
    private JPanel lista;
    private ArrayList<JCheckBox> casillas;
    private ActionListener alCambiar;

    public CheckBoxListEtiquetas() {
        controladora = Controladora.getInstance();
        casillas = new ArrayList<>();
        setLayout(new BorderLayout());
        setBackground(Colores.BEIGE);

        lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(Colores.BEIGE);
        add(new JScrollPane(lista), BorderLayout.CENTER);
        actualizar();
    }

    public void setAlCambiar(ActionListener accion) {
        alCambiar = accion;
        actualizar();
    }

    public void actualizar() {
        ArrayList<String> seleccionadas = new ArrayList<>();
        for (JCheckBox casilla : casillas) {
            if (casilla.isSelected()) {
                seleccionadas.add(casilla.getText());
            }
        }

        casillas.clear();
        lista.removeAll();
        ArrayList<String> etiquetas = controladora.verEtiquetas();
        etiquetas.sort(String.CASE_INSENSITIVE_ORDER);
        for (String nombre : etiquetas) {
            JCheckBox casilla = new JCheckBox(nombre);
            casilla.setBackground(Colores.BEIGE);
            casilla.setForeground(Colores.ROJO_MAHOGANY);
            casilla.setFont(Fuentes.GENERAL_SMALL);
            casilla.setSelected(seleccionadas.contains(nombre));
            if (alCambiar != null) {
                casilla.addActionListener(alCambiar);
            }
            casillas.add(casilla);
            lista.add(casilla);
        }
        lista.revalidate();
        lista.repaint();
    }

    public ArrayList<Etiqueta> getEtiquetasSeleccionadas() throws Exception {
        ArrayList<Etiqueta> resultado = new ArrayList<>();
        for (JCheckBox casilla : casillas) {
            if (casilla.isSelected()) {
                resultado.add(new Etiqueta(casilla.getText()));
            }
        }
        return resultado;
    }
}
