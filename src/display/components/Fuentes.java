package display.components;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

public final class Fuentes {
    public static Font GENERAL_SMALL;
    public static Font MENU;
    public static Font GENERAL;

    static { crearFuentes(); }

    private Fuentes() {}

    public static void crearFuentes() {
        Font base = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
        try (InputStream recurso = Fuentes.class.getResourceAsStream("/fonts/Montserrat/static/Montserrat-Regular.ttf")) {
            if (recurso != null) base = Font.createFont(Font.TRUETYPE_FONT, recurso);
        } catch (IOException | FontFormatException ex) {
            System.err.println("No se pudo cargar Montserrat: " + ex.getMessage());
        }
        GENERAL_SMALL = base.deriveFont(16f);
        GENERAL = base.deriveFont(24f);
        MENU = base.deriveFont(40f);
    }
}
