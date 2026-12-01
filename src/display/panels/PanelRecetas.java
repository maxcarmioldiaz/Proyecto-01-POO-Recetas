package display.panels;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import display.components.Navegacion;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PanelRecetas extends JPanel {
    private Controladora controladora;
    private DefaultListModel<String> modelo;
    private JList<String> lista;

    public PanelRecetas() {
        controladora = Controladora.getInstance();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        setBackground(Colores.AZUL_NAVY);

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        JButton volver = new JButton("←");
        volver.addActionListener(e -> Navegacion.mostrar(this, "inicio"));
        superior.add(volver, BorderLayout.WEST);

        JLabel titulo = new JLabel("Recetas disponibles", SwingConstants.CENTER);
        titulo.setFont(Fuentes.GENERAL);
        titulo.setForeground(Colores.BEIGE);
        superior.add(titulo, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        modelo = new DefaultListModel<>();
        lista = new JList<>(modelo);
        lista.setFont(Fuentes.GENERAL_SMALL);
        lista.setBackground(Colores.BEIGE);
        lista.setForeground(Colores.ROJO_MAHOGANY);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(1, 4, 8, 0));
        botones.setOpaque(false);
        JButton agregar = crearBoton("Agregar");
        JButton eliminar = crearBoton("Eliminar");
        JButton editar = crearBoton("Editar");
        JButton ver = crearBoton("Ver");
        botones.add(agregar);
        botones.add(eliminar);
        botones.add(editar);
        botones.add(ver);
        add(botones, BorderLayout.SOUTH);

        agregar.addActionListener(e -> {
            try {
                Navegacion.abrirCrearReceta(this);
            } catch (Exception ex) {
                mostrarError(ex);
            }
        });
        eliminar.addActionListener(e -> eliminar());
        editar.addActionListener(e -> editar());
        ver.addActionListener(e -> ver());
        addHierarchyListener(e -> {
            if (isShowing()) {
                actualizar();
            }
        });
        actualizar();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(Colores.BEIGE);
        boton.setForeground(Colores.ROJO_MAHOGANY);
        boton.setFont(Fuentes.GENERAL_SMALL);
        return boton;
    }

    public void actualizar() {
        String seleccion = lista.getSelectedValue();
        ArrayList<String> nombres = controladora.verRecetas();
        nombres.sort(String.CASE_INSENSITIVE_ORDER);
        modelo.clear();
        for (String nombre : nombres) {
            modelo.addElement(nombre);
        }
        if (seleccion != null) {
            lista.setSelectedValue(seleccion, true);
        }
    }

    private int obtenerPosicion() {
        String nombre = lista.getSelectedValue();
        if (nombre == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una receta.");
            return -1;
        }
        int posicion = controladora.verRecetas().indexOf(nombre);
        if (posicion < 0) {
            JOptionPane.showMessageDialog(this, "La receta ya no existe.");
        }
        return posicion;
    }

    private void ver() {
        int posicion = obtenerPosicion();
        if (posicion < 0) return;
        try {
            Navegacion.abrirVerReceta(this, posicion);
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void editar() {
        int posicion = obtenerPosicion();
        if (posicion < 0) return;
        try {
            Navegacion.abrirEditarReceta(this, posicion);
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void eliminar() {
        int posicion = obtenerPosicion();
        if (posicion < 0) return;
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la receta seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) return;
        try {
            controladora.deleteReceta(posicion);
            actualizar();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
