package display.components;

import display.panels.PanelNavegacion;

import javax.swing.*;

public final class Navegacion {

    private Navegacion() {}

    public static void mostrar(JPanel origen, String destino) {

        PanelNavegacion contenido = obtenerPanelNavegacion(origen);

        contenido.setUpPanelNavegacion(destino);
    }

    public static void abrirCrearReceta(JPanel origen) {

        PanelNavegacion contenido = obtenerPanelNavegacion(origen);

        contenido.abrirCrearReceta();
    }

    public static void abrirEditarReceta(JPanel origen,
                                         Integer posReceta)
            throws Exception {

        PanelNavegacion contenido = obtenerPanelNavegacion(origen);

        contenido.abrirEditarReceta(posReceta);
    }

    public static void abrirVerReceta(JPanel origen, Integer posReceta)
            throws Exception {
        obtenerPanelNavegacion(origen).abrirVerReceta(posReceta);
    }

    public static void volverDesdeVerReceta(JPanel origen) {
        obtenerPanelNavegacion(origen).volverDesdeVerReceta();
    }

    private static PanelNavegacion obtenerPanelNavegacion(
            JPanel origen) {

        PanelNavegacion contenido =
                (PanelNavegacion) SwingUtilities.getAncestorOfClass(
                        PanelNavegacion.class, origen
                );

        if (contenido == null) {

            throw new IllegalStateException(
                    "No se encontro el panel de navegacion."
            );
        }

        return contenido;
    }
}