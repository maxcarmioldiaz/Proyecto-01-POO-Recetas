package display.components;

import control.Controladora;
import javax.swing.*;
import java.awt.*;

public class PanelImagenes extends JPanel {
    private final Controladora c = Controladora.getInstance();
    private final DefaultListModel<String> modelo = new DefaultListModel<>();
    private final JList<String> lista = new JList<>(modelo);

    public PanelImagenes() {
        super(new BorderLayout());
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                ImageIcon imagen = new ImageIcon(value.toString());
                if (imagen.getIconWidth() > 0) label.setIcon(new ImageIcon(imagen.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH)));
                label.setText(new java.io.File(value.toString()).getName());
                return label;
            }
        });
        add(new JScrollPane(lista), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        JButton agregar = new JButton("+"), eliminar = new JButton("-");
        botones.add(agregar); botones.add(eliminar); add(botones, BorderLayout.SOUTH);
        agregar.addActionListener(e -> {
            JFileChooser selector = new JFileChooser();
            selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes", "png", "jpg", "jpeg", "gif"));
            if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    if (javax.imageio.ImageIO.read(selector.getSelectedFile()) == null) throw new Exception("Archivo de imagen inválido");
                    c.agregarImagenAReceta(selector.getSelectedFile().getAbsolutePath()); actualizar();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });
        eliminar.addActionListener(e -> {
            String seleccion = lista.getSelectedValue();
            if (seleccion == null || JOptionPane.showConfirmDialog(this, "¿Quitar foto?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try { c.eliminarImagenDeReceta(seleccion); actualizar(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        actualizar();
    }
    private void actualizar() {
        try { java.util.List<String> fotos = c.getImagenesReceta(); modelo.clear(); fotos.forEach(modelo::addElement); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
