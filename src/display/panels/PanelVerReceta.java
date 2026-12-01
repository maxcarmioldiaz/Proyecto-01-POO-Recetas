package display.panels;

import control.Controladora;
import display.components.Colores;
import display.components.Fuentes;
import display.components.Navegacion;
import logic.Etiqueta;
import logic.IngredienteContado;
import logic.Receta;
import logic.Utensilio;

import javax.swing.*;
import java.awt.*;

public class PanelVerReceta extends JPanel {
    private Controladora controladora;
    private JPanel contenido;

    public PanelVerReceta() {
        controladora = Controladora.getInstance();
        setLayout(new BorderLayout(10, 10));
        setBackground(Colores.AZUL_NAVY);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        JButton volver = new JButton("←");
        volver.addActionListener(e -> Navegacion.volverDesdeVerReceta(this));
        arriba.add(volver, BorderLayout.WEST);
        JLabel titulo = new JLabel("Ver receta", SwingConstants.CENTER);
        titulo.setFont(Fuentes.GENERAL);
        titulo.setForeground(Colores.BEIGE);
        arriba.add(titulo, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Colores.BEIGE);
        contenido.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        add(new JScrollPane(contenido), BorderLayout.CENTER);

        addPropertyChangeListener("posReceta", e -> {
            if (e.getNewValue() != null) {
                actualizar();
            }
        });
        addHierarchyListener(e -> {
            if (isShowing() && getClientProperty("posReceta") != null) {
                actualizar();
            }
        });
    }

    public void actualizar() {
        Integer posicion = (Integer) getClientProperty("posReceta");
        if (posicion == null) return;
        try {
            Receta receta = controladora.obtenerReceta(posicion);
            contenido.removeAll();
            agregarTitulo(receta.getNombre());
            agregarTexto("Duración (horas):", receta.getDuracion() == null ? "Sin indicar" : receta.getDuracion().toString());
            agregarTexto("Dificultad:", receta.getDificultad() == null ? "Sin indicar" : receta.getDificultad().toString());
            agregarTexto("Porciones:", receta.getPorciones() == null ? "Sin indicar" : receta.getPorciones().toString());

            String ingredientes = "";
            if (receta.getIngredientes() != null) {
                for (IngredienteContado ingrediente : receta.getIngredientes()) {
                    ingredientes += ingrediente.getIngrediente().getNombre() + " - " + ingrediente.getCantidad() + "\n";
                }
            }
            agregarTexto("Ingredientes:", ingredientes);

            String utensilios = "";
            if (receta.getUtensilios() != null) {
                for (Utensilio utensilio : receta.getUtensilios()) {
                    utensilios += utensilio.getNombre() + "\n";
                }
            }
            agregarTexto("Utensilios:", utensilios);

            String etiquetas = "";
            if (receta.getEtiquetas() != null) {
                for (Etiqueta etiqueta : receta.getEtiquetas()) {
                    if (!etiquetas.isEmpty()) etiquetas += ", ";
                    etiquetas += etiqueta.getNombre();
                }
            }
            agregarTexto("Etiquetas:", etiquetas);
            agregarTexto("Procedimiento:", receta.getDescripcion());

            JLabel tituloFotos = new JLabel("Fotografías:");
            tituloFotos.setFont(Fuentes.GENERAL_SMALL);
            tituloFotos.setForeground(Colores.ROJO_MAHOGANY);
            contenido.add(tituloFotos);
            JPanel fotos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            fotos.setBackground(Colores.BEIGE);
            if (receta.getImagenes() != null) {
                for (String ruta : receta.getImagenes()) {
                    ImageIcon imagen = new ImageIcon(ruta);
                    JLabel vista = new JLabel();
                    if (imagen.getIconWidth() > 0) {
                        vista.setIcon(new ImageIcon(imagen.getImage().getScaledInstance(110, 90, Image.SCALE_SMOOTH)));
                    } else {
                        vista.setText(new java.io.File(ruta).getName());
                    }
                    fotos.add(vista);
                }
            }
            if (fotos.getComponentCount() == 0) {
                fotos.add(new JLabel("Sin fotografías"));
            }
            contenido.add(fotos);
            contenido.revalidate();
            contenido.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarTitulo(String titulo) {
        JLabel nombre = new JLabel(titulo);
        nombre.setFont(Fuentes.GENERAL);
        nombre.setForeground(Colores.ROJO_MAHOGANY);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(nombre);
    }

    private void agregarTexto(String titulo, String texto) {
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(Fuentes.GENERAL_SMALL);
        etiqueta.setForeground(Colores.ROJO_MAHOGANY);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(etiqueta);

        JTextArea campo = new JTextArea(texto == null || texto.isEmpty() ? "Sin indicar" : texto);
        campo.setEditable(false);
        campo.setLineWrap(true);
        campo.setWrapStyleWord(true);
        campo.setFont(Fuentes.GENERAL_SMALL);
        campo.setBackground(Colores.BEIGE);
        campo.setForeground(Colores.ROJO_MAHOGANY);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        int lineas = Math.max(campo.getLineCount(), (campo.getText().length() + 55) / 56);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(40, lineas * 25)));
        contenido.add(campo);
    }
}
