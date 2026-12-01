package display.dialogs;

import control.Controladora;

import java.awt.*;

public class DialogCrearIngrediente extends DialogCrear {

    public DialogCrearIngrediente(Color azul, Color beige, Color rojo, Font font, Window propietario) {
        super(azul, beige, rojo, font, "Agregar Ingrediente", "Escriba el ingrediente...", "/images/ingredientes.jpg", propietario);
    }

    @Override
    protected void crear(String nombre) throws Exception {
        Controladora controladora = Controladora.getInstance();
        controladora.addIngrediente(nombre);
    }
}