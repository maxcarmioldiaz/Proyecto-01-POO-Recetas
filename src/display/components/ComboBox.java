package display.components;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ComboBox extends JComboBox<String> {
    public ComboBox(String criterio, Color BASE, List<String> elements,
                    Color TEXTO, Font GENERAL, Font BOTONES) {
        super(elements.toArray(new String[0]));
        setBackground(BASE);
        setForeground(TEXTO);
        setFont(GENERAL);
        setToolTipText(criterio);
        getAccessibleContext().setAccessibleName(criterio);
    }

    public String getElementoSeleccionado() {
        return (String) getSelectedItem();
    }
}
