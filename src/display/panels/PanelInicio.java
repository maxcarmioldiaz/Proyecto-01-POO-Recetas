package display.panels;

import display.components.Navegacion;
import javax.swing.*;
import java.awt.*;

public class PanelInicio extends JPanel {
    public PanelInicio(Color BASE, Color BOTONES, Color TEXTO, Font FONT_BOTONES) {
        setLayout(new BorderLayout(0, 24));
        setBackground(BASE);
        setBorder(BorderFactory.createEmptyBorder(36, 35, 48, 35));

        JLabel titulo = new JLabel("Recetas", SwingConstants.CENTER);
        titulo.setForeground(BOTONES);
        titulo.setFont(FONT_BOTONES);
        titulo.setPreferredSize(new Dimension(200, 150));
        add(titulo, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(4, 1, 0, 21));
        menu.setOpaque(false);
        String[] nombres = {"¿Qué cocinar?", "Recetas", "Alacena", "Utensilios"};
        String[] destinos = {"que_cocinar", "recetas", "ingredientes", "utensilios"};
        for (int i = 0; i < nombres.length; i++) {
            JButton boton = new JButton(nombres[i]);
            boton.setBackground(BOTONES);
            boton.setForeground(TEXTO);
            boton.setFont(FONT_BOTONES.deriveFont(28f));
            boton.setFocusPainted(false);
            final String destino = destinos[i];
            boton.addActionListener(e -> Navegacion.mostrar(this, destino));
            menu.add(boton);
        }
        add(menu, BorderLayout.CENTER);
    }
}
