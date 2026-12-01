package display.frames;

import control.Controladora;
import display.panels.PanelNavegacion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    private static final String ARCHIVO_DATOS = "datos.dat";

    private Controladora controladora = Controladora.getInstance();

    public MainFrame() {
        super("Recetas");

        try {
            controladora.cargarDatos(ARCHIVO_DATOS);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        setLayout(new BorderLayout());
        add(new PanelNavegacion(), BorderLayout.CENTER);

        setSize(420, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    controladora.guardarDatos(ARCHIVO_DATOS);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainFrame.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                dispose();
                System.exit(0);
            }
        });
    }
}