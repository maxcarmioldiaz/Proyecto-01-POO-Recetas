package logic;

import java.io.Serializable;

public class Ingrediente implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private Boolean disponible;

    public Ingrediente(String nombre) throws Exception {
        if (nombre == null || nombre.trim().isEmpty())
            throw new Exception("Nombre no puede estar vacio");
        this.disponible = false;
        this.nombre = nombre;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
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
