package display.panels;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import display.components.Navegacion;
import display.components.ComboBox;
import display.frames.CheckBoxListEtiquetas;
import logic.Dificultad;
import logic.Pair;
import logic.Receta;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

public class PanelQueCocinar extends JPanel {
    private Controladora controladora;
    private ComboBox duracion;
    private ComboBox dificultad;
    private CheckBoxListEtiquetas etiquetas;
    private DefaultListModel<String> modelo;
    private JList<String> lista;
    private ArrayList<Receta> recetas;

    public PanelQueCocinar() {
        controladora = Controladora.getInstance();
        recetas = new ArrayList<>();
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        setBackground(Colores.AZUL_NAVY);

        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.setOpaque(false);
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setOpaque(false);
        JButton volver = new JButton("←");
        volver.addActionListener(e -> Navegacion.mostrar(this, "inicio"));
        titulo.add(volver, BorderLayout.WEST);
        JLabel texto = new JLabel("¿Qué cocinar?", SwingConstants.CENTER);
        texto.setFont(Fuentes.GENERAL);
        texto.setForeground(Colores.BEIGE);
        titulo.add(texto, BorderLayout.CENTER);
        superior.add(titulo, BorderLayout.NORTH);

        JPanel filtros = new JPanel(new GridLayout(2, 2, 6, 6));
        filtros.setOpaque(false);
        duracion = new ComboBox("Duración", Colores.BEIGE,
                Arrays.asList("Todas", "0-30 min", "30-60 min", "Más de 60 min"),
                Colores.ROJO_MAHOGANY, Fuentes.GENERAL_SMALL, Fuentes.GENERAL_SMALL);
        dificultad = new ComboBox("Dificultad", Colores.BEIGE,
                Arrays.asList("Todas", "Fácil", "Medio", "Difícil", "Experto"),
                Colores.ROJO_MAHOGANY, Fuentes.GENERAL_SMALL, Fuentes.GENERAL_SMALL);
        filtros.add(crearEtiqueta("Duración:"));
        filtros.add(duracion);
        filtros.add(crearEtiqueta("Dificultad:"));
        filtros.add(dificultad);
        superior.add(filtros, BorderLayout.SOUTH);
        add(superior, BorderLayout.NORTH);

        modelo = new DefaultListModel<>();
        lista = new JList<>(modelo);
        lista.setFont(Fuentes.GENERAL_SMALL);
        lista.setBackground(Colores.BEIGE);
        lista.setForeground(Colores.ROJO_MAHOGANY);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel lateral = new JPanel(new BorderLayout(0, 6));
        lateral.setPreferredSize(new Dimension(185, 200));
        lateral.setOpaque(false);
        lateral.add(crearEtiqueta("Etiquetas:"), BorderLayout.NORTH);
        etiquetas = new CheckBoxListEtiquetas();
        etiquetas.setAlCambiar(e -> actualizar());
        lateral.add(etiquetas, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);

        JButton ver = new JButton("Ver receta");
        ver.setBackground(Colores.BEIGE);
        ver.setForeground(Colores.ROJO_MAHOGANY);
        ver.setFont(Fuentes.GENERAL_SMALL);
        ver.addActionListener(e -> ver());
        add(ver, BorderLayout.SOUTH);
        duracion.addActionListener(e -> actualizar());
        dificultad.addActionListener(e -> actualizar());
        addHierarchyListener(e -> {
            if (isShowing()) {
                etiquetas.actualizar();
                actualizar();
            }
        });
        actualizar();
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Fuentes.GENERAL_SMALL);
        etiqueta.setForeground(Colores.BEIGE);
        return etiqueta;
    }

    public void actualizar() {
        try {
            ArrayList<Pair<Receta, Integer>> resultado = controladora.filtrarPorIngredientesYutensilios();
            int opcionDificultad = dificultad.getSelectedIndex();
            if (opcionDificultad > 0) {
                resultado = controladora.filtrarPorDificultad(Dificultad.values()[opcionDificultad - 1], resultado);
            }
            if (!etiquetas.getEtiquetasSeleccionadas().isEmpty()) {
                resultado = controladora.filtrarPorEtiqueta(etiquetas.getEtiquetasSeleccionadas(), resultado);
            }

            int opcionDuracion = duracion.getSelectedIndex();
            recetas.clear();
            modelo.clear();
            for (Pair<Receta, Integer> par : resultado) {
                Receta receta = par.getKey();
                Double horas = receta.getDuracion();
                if (opcionDuracion > 0) {
                    if (horas == null) continue;
                    double minutos = horas * 60;
                    if (opcionDuracion == 1 && minutos > 30) continue;
                    if (opcionDuracion == 2 && (minutos <= 30 || minutos > 60)) continue;
                    if (opcionDuracion == 3 && minutos <= 60) continue;
                }
                recetas.add(receta);
                int faltantes = par.getValue();
                modelo.addElement(receta.getNombre() + "  -  " +
                        (faltantes == 0 ? "Todo disponible" : faltantes + " faltante(s)"));
            }
            if (modelo.isEmpty()) {
                modelo.addElement("No se encontraron recetas.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ver() {
        int seleccionado = lista.getSelectedIndex();
        if (seleccionado < 0 || seleccionado >= recetas.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione una receta.");
            return;
        }
        int posicion = controladora.verRecetas().indexOf(recetas.get(seleccionado).getNombre());
        if (posicion < 0) {
            JOptionPane.showMessageDialog(this, "La receta ya no existe.");
            return;
        }
        try {
            Navegacion.abrirVerReceta(this, posicion);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
