package logic;

import java.io.Serializable;

public class Etiqueta implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;

    public Etiqueta(String nombre) throws Exception {
        if (nombre == null || nombre.trim().isEmpty())
            throw new Exception("Nombre no puede estar vacio");
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws Exception {
        if (nombre == null || nombre.trim().isEmpty())
            throw new Exception("Nombre no puede estar vacio");
        this.nombre = nombre;
    }
}
