package logic;

public class IngredienteContado {
    private String cantidad;
    private Ingrediente ingrediente;

    public IngredienteContado(Ingrediente ingrediente, String cantidad) throws Exception {
        if (cantidad.equals("") || cantidad == null)
            throw new Exception("La cantidad no puede estar vacia");
        this.cantidad = cantidad;
        this.ingrediente = ingrediente;
    }

    public String getCantidad() {
        return cantidad;
    }

    public void setCantidad(String cantidad) throws Exception {
        if (cantidad == null || cantidad.equals(""))
            throw new Exception("La cantidad no puede estar vacia");
        this.cantidad = cantidad;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.ingrediente = ingrediente;
    }

    public Ingrediente getIngrediente() {
        return ingrediente;
    }
}
