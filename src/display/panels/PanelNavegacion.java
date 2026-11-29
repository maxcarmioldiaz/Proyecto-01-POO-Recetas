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

    private String pantallaActual = "inicio";

    public PanelNavegacion() {

        c = Controladora.getInstance();

        cardLayout = new CardLayout();
        setLayout(cardLayout);

        add(new PanelInicio(
                Colores.AZUL_NAVY,
                Colores.BEIGE,
                Colores.ROJO_MAHOGANY,
                Fuentes.MENU
        ), "inicio");

        add(new PanelQueCocinar(), "que_cocinar");

        add(new PanelRecetas(), "recetas");

        add(new PanelUtensilios(
                Colores.AZUL_NAVY,
                Colores.BEIGE,
                Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL,
                Fuentes.GENERAL_SMALL
        ), "utensilios");

        add(new PanelIngredientes(
                Colores.AZUL_NAVY,
                Colores.BEIGE,
                Colores.ROJO_MAHOGANY,
                Fuentes.GENERAL,
                Fuentes.GENERAL_SMALL
        ), "ingredientes");

        add(new PanelVerReceta(), "ver_receta");
    }

    public void setUpPanelNavegacion(String nombre) {

        if (!pantallaActual.equals(nombre)) {

            if (pantallaActual.equals("crear_receta")) {

                c.cancelarRecetaTemporal();

                remove(panelCrearReceta);
                panelCrearReceta = null;

            } else if (pantallaActual.equals("editar_receta")) {

                c.cancelarRecetaTemporal();

                remove(panelEditarReceta);
                panelEditarReceta = null;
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

            add(panelCrearReceta, "crear_receta");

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

            add(panelEditarReceta, "editar_receta");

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

    private void comprobarSinFormulario() {

        if (pantallaActual.equals("crear_receta") ||
                pantallaActual.equals("editar_receta")) {

            throw new IllegalStateException(
                    "Primero confirme o cancele la receta actual."
            );
        }
    }
}