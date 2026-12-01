package display.panels;

import control.Controladora;
import display.components.*;

import javax.swing.*;
import java.awt.*;

public class PanelNavegacion extends JPanel {

    private CardLayout cardLayout;
    private Controladora c;

    private PanelCrearReceta panelCrearReceta;
    private PanelEditarReceta panelEditarReceta;
    private final PanelVerReceta panelVerReceta;

    private String pantallaActual = "inicio";
    private String origenVerReceta = "recetas";

    public PanelNavegacion() {

        c = Controladora.getInstance();

        cardLayout = new CardLayout();
        setLayout(cardLayout);

        registrarPanel(new PanelInicio(
                Colores.AZUL_NAVY,
                Colores.BEIGE,
                Colores.ROJO_MAHOGANY,
                Fuentes.MENU
        ), "inicio");

        registrarPanel(new PanelQueCocinar(), "que_cocinar");

        registrarPanel(new PanelRecetas(), "recetas");

        registrarPanel(new PanelUtensilios(
                Colores.AZUL_NAVY,
                Colores.BEIGE,
                Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL,
                Fuentes.GENERAL_SMALL
        ), "utensilios");

        registrarPanel(new PanelIngredientes(
                Colores.AZUL_NAVY,
                Colores.BEIGE,
                Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL,
                Fuentes.GENERAL_SMALL
        ), "ingredientes");

        panelVerReceta = new PanelVerReceta();
        registrarPanel(panelVerReceta, "ver_receta");
    }

    private void registrarPanel(JPanel panel, String nombre) {
        panel.setName(nombre);
        add(panel, nombre);
    }

    private boolean existePantalla(String nombre) {
        for (Component componente : getComponents()) {
            if (nombre != null && nombre.equals(componente.getName())) {
                return true;
            }
        }
        return false;
    }

    public void setUpPanelNavegacion(String nombre) {

        if (!existePantalla(nombre)) {
            throw new IllegalArgumentException("Pantalla no registrada: " + nombre);
        }
        if ("ver_receta".equals(nombre) && panelVerReceta.getClientProperty("posReceta") == null) {
            throw new IllegalStateException("Primero seleccione una receta.");
        }

        if (!pantallaActual.equals(nombre)) {

            if (pantallaActual.equals("crear_receta")) {

                c.cancelarRecetaTemporal();

                remove(panelCrearReceta);
                panelCrearReceta = null;

            } else if (pantallaActual.equals("editar_receta")) {

                c.cancelarRecetaTemporal();

                remove(panelEditarReceta);
                panelEditarReceta = null;
            } else if (pantallaActual.equals("ver_receta")) {
                panelVerReceta.putClientProperty("posReceta", null);
                origenVerReceta = "recetas";
            }
        }

        cardLayout.show(this, nombre);

        pantallaActual = nombre;

        revalidate();
        repaint();
    }

    public void abrirCrearReceta() {

        comprobarSinFormulario();

        c.nuevaRecetaTemporal();

        try {
            panelCrearReceta = new PanelCrearReceta();

            registrarPanel(panelCrearReceta, "crear_receta");

            setUpPanelNavegacion("crear_receta");

        } catch (RuntimeException ex) {

            c.cancelarRecetaTemporal();

            if (panelCrearReceta != null) {
                remove(panelCrearReceta);
                panelCrearReceta = null;
            }

            throw ex;
        }
    }

    public void abrirEditarReceta(Integer posReceta)
            throws Exception {

        comprobarSinFormulario();

        c.editarRecetaTemporal(posReceta);

        try {
            panelEditarReceta = new PanelEditarReceta();

            registrarPanel(panelEditarReceta, "editar_receta");

            setUpPanelNavegacion("editar_receta");

        } catch (RuntimeException ex) {

            c.cancelarRecetaTemporal();

            if (panelEditarReceta != null) {
                remove(panelEditarReceta);
                panelEditarReceta = null;
            }

            throw ex;
        }
    }

    public void abrirVerReceta(Integer posReceta) throws Exception {
        comprobarSinFormulario();
        c.obtenerReceta(posReceta); // Comprueba que la posición exista.
        if (!"ver_receta".equals(pantallaActual)) {
            origenVerReceta = pantallaActual;
        }
        panelVerReceta.putClientProperty("posReceta", posReceta);
        setUpPanelNavegacion("ver_receta");
    }

    public void volverDesdeVerReceta() {
        if (!"ver_receta".equals(pantallaActual)) {
            throw new IllegalStateException("No se está consultando una receta.");
        }
        setUpPanelNavegacion(origenVerReceta);
    }

    private void comprobarSinFormulario() {

        if (pantallaActual.equals("crear_receta") ||
                pantallaActual.equals("editar_receta")) {

            throw new IllegalStateException(
                    "Primero confirme o cancele la receta actual."
            );
        }
    }
}