package display.panels;

import control.Controladora;
import display.behaviours.ScrollPaneEtiquetaBehaviour;
import display.behaviours.ScrollPaneIngredienteBehaviour;
import display.behaviours.ScrollPaneUtensilioBehaviour;
import display.components.Colores;
import display.components.Fuentes;
import display.components.Navegacion;
import display.components.PanelImagenes;
import display.components.ScrollPaneAndOptions;
import logic.Dificultad;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

public class PanelCrearReceta extends JPanel {
    private Controladora controladora;
    private JTextField nombre;
    private JTextField duracion;
    private JTextField porciones;
    private JComboBox<String> dificultad;
    private JTextArea procedimiento;

    public PanelCrearReceta() {
        this(false);
    }

    protected PanelCrearReceta(boolean editando) {
        controladora = Controladora.getInstance();
        setLayout(new BorderLayout(8, 8));
        setBackground(Colores.AZUL_NAVY);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        JButton volver = new JButton("←");
        volver.addActionListener(e -> Navegacion.mostrar(this, "recetas"));
        superior.add(volver, BorderLayout.WEST);
        JLabel titulo = new JLabel(editando ? "Editar receta" : "Crear receta", SwingConstants.CENTER);
        titulo.setFont(Fuentes.GENERAL);
        titulo.setForeground(Colores.BEIGE);
        superior.add(titulo, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setBackground(Colores.AZUL_NAVY);

        JPanel datos = new JPanel(new GridLayout(4, 2, 8, 8));
        datos.setOpaque(false);
        datos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        datos.setAlignmentX(Component.LEFT_ALIGNMENT);
        datos.add(crearEtiqueta("Nombre:"));
        nombre = crearCampo();
        datos.add(nombre);
        datos.add(crearEtiqueta("Duración en horas:"));
        duracion = crearCampo();
        datos.add(duracion);
        datos.add(crearEtiqueta("Dificultad:"));
        dificultad = new display.components.ComboBox("Dificultad", Colores.BEIGE,
                Arrays.asList("Fácil", "Medio", "Difícil", "Experto"),
                Colores.ROJO_MAHOGANY, Fuentes.GENERAL_SMALL, Fuentes.GENERAL_SMALL);
        datos.add(dificultad);
        datos.add(crearEtiqueta("Porciones:"));
        porciones = crearCampo();
        datos.add(porciones);
        formulario.add(datos);
        formulario.add(Box.createVerticalStrut(12));

        JPanel secciones = new JPanel(new GridLayout(2, 2, 8, 8));
        secciones.setOpaque(false);
        ScrollPaneAndOptions ingredientes = new ScrollPaneAndOptions("Ingredientes",
                new ScrollPaneIngredienteBehaviour(), Colores.BEIGE, Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL_SMALL, Fuentes.GENERAL_SMALL);
        ScrollPaneAndOptions utensilios = new ScrollPaneAndOptions("Utensilios",
                new ScrollPaneUtensilioBehaviour(), Colores.BEIGE, Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL_SMALL, Fuentes.GENERAL_SMALL);
        ScrollPaneAndOptions etiquetas = new ScrollPaneAndOptions("Etiquetas",
                new ScrollPaneEtiquetaBehaviour(), Colores.BEIGE, Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL_SMALL, Fuentes.GENERAL_SMALL);
        PanelImagenes imagenes = new PanelImagenes();
        secciones.add(ingredientes);
        secciones.add(utensilios);
        secciones.add(etiquetas);
        secciones.add(imagenes);
        secciones.setPreferredSize(new Dimension(620, 420));
        secciones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
        secciones.setAlignmentX(Component.LEFT_ALIGNMENT);
        formulario.add(secciones);
        formulario.add(Box.createVerticalStrut(12));

        formulario.add(crearEtiqueta("Procedimiento:"));
        procedimiento = new JTextArea(6, 30);
        procedimiento.setFont(Fuentes.GENERAL_SMALL);
        procedimiento.setLineWrap(true);
        procedimiento.setWrapStyleWord(true);
        procedimiento.setBackground(Colores.BEIGE);
        procedimiento.setForeground(Colores.ROJO_MAHOGANY);
        JScrollPane scrollTexto = new JScrollPane(procedimiento);
        scrollTexto.setPreferredSize(new Dimension(620, 150));
        scrollTexto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        scrollTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
        formulario.add(scrollTexto);
        add(new JScrollPane(formulario), BorderLayout.CENTER);

        JButton guardar = new JButton(editando ? "Guardar cambios" : "Crear receta");
        guardar.setBackground(Colores.BEIGE);
        guardar.setForeground(Colores.ROJO_MAHOGANY);
        guardar.setFont(Fuentes.GENERAL_SMALL);
        guardar.addActionListener(e -> guardar());
        add(guardar, BorderLayout.SOUTH);

        if (editando) {
            cargarDatos();
        }
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Fuentes.GENERAL_SMALL);
        etiqueta.setForeground(Colores.BEIGE);
        return etiqueta;
    }

    private JTextField crearCampo() {
        JTextField campo = new JTextField();
        campo.setFont(Fuentes.GENERAL_SMALL);
        campo.setBackground(Colores.BEIGE);
        campo.setForeground(Colores.ROJO_MAHOGANY);
        return campo;
    }

    private void cargarDatos() {
        try {
            ArrayList<String> datos = controladora.verReceta();
            nombre.setText(datos.get(0));
            duracion.setText(datos.get(1));
            String textoDificultad = datos.get(2);
            if (textoDificultad.equals("Medio")) dificultad.setSelectedIndex(1);
            else if (textoDificultad.equals("Difícil")) dificultad.setSelectedIndex(2);
            else if (textoDificultad.equals("Experto")) dificultad.setSelectedIndex(3);
            porciones.setText(datos.get(3));
            procedimiento.setText(datos.get(4));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardar() {
        try {
            String textoNombre = nombre.getText().trim();
            String textoProcedimiento = procedimiento.getText().trim();
            if (textoNombre.isEmpty() || textoProcedimiento.isEmpty()) {
                throw new Exception("Escriba el nombre y el procedimiento.");
            }
            Double horas = null;
            if (!duracion.getText().trim().isEmpty()) {
                horas = Double.parseDouble(duracion.getText().trim().replace(',', '.'));
            }
            Integer cantidad = null;
            if (!porciones.getText().trim().isEmpty()) {
                cantidad = Integer.parseInt(porciones.getText().trim());
            }
            Dificultad nivel = Dificultad.values()[dificultad.getSelectedIndex()];
            controladora.actualizarDatosRecetaTemporal(textoNombre, horas, nivel, cantidad, textoProcedimiento);
            controladora.confirmarRecetaTemporal();
            Navegacion.mostrar(this, "recetas");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Escriba números válidos para duración y porciones.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
