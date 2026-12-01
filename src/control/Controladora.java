package control;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import logic.Dificultad;
import logic.Etiqueta;
import logic.Ingrediente;
import logic.IngredienteContado;
import logic.Pair;
import logic.Receta;
import logic.RecetaTemporal;
import logic.Utensilio;
import java.text.Normalizer;
import java.util.Locale;

public class Controladora implements Serializable {
    private static final long serialVersionUID = 1L;
    private static Controladora instance = null;
    private static final String CANTIDAD_POR_DEFECTO = "Al gusto";
    private Map<String, Ingrediente> ingredientesUsuario;
    private Map<String, Utensilio> utensiliosUsuario;
    private Map<String, Receta> recetas;
    private Map<String, Etiqueta> etiquetas;
    // Borrador sobre el que operan los métodos sin posición (verReceta, getIngredientesReceta, etc.)
    private transient RecetaTemporal recetaTemporal;
    // Receta que se está modificando con el borrador (null si el borrador es para crear una receta nueva)
    private transient Receta recetaEnEdicion;

    private Controladora() {
        ingredientesUsuario = new LinkedHashMap<>();
        utensiliosUsuario = new LinkedHashMap<>();
        recetas = new LinkedHashMap<>();
        etiquetas = new LinkedHashMap<>();
        recetaTemporal = null;
        recetaEnEdicion = null;
    }

    public static Controladora getInstance() {
        if (instance == null) instance = new Controladora();
        return instance;
    }

    // ------------------------------------------------------------------
    // Métodos privados de apoyo
    // ------------------------------------------------------------------

    // Las claves de los mapas ignoran mayúsculas y espacios en los extremos
    private String normalizar(String texto) {
        return texto == null ? "" : Normalizer.normalize(Normalizer.normalize(texto.trim().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD).replaceAll("\\u0301", ""), Normalizer.Form.NFC);
    }

    private void validarNombre(String nombre, String entidad) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El nombre " + entidad + " no puede estar vacío.");
        }
    }

    private void validarPosicion(Integer pos, int tamano, String descripcion) throws Exception {
        if (pos == null || pos < 0 || pos >= tamano) {
            throw new Exception("La posición " + descripcion + " no es válida.");
        }
    }

    private <T> T obtenerPorPosicion(Map<String, T> mapa, Integer pos, String descripcion) throws Exception {
        validarPosicion(pos, mapa.size(), descripcion);
        return new ArrayList<>(mapa.values()).get(pos);
    }

    // Se reconstruye el mapa para actualizar la clave sin cambiar el orden de las posiciones
    private <T> Map<String, T> reemplazarClave(Map<String, T> mapa, T objeto, String claveNueva) {
        Map<String, T> nuevoMapa = new LinkedHashMap<>();
        for (Map.Entry<String, T> entrada : mapa.entrySet()) {
            if (entrada.getValue() == objeto) {
                nuevoMapa.put(claveNueva, objeto);
            } else {
                nuevoMapa.put(entrada.getKey(), entrada.getValue());
            }
        }
        return nuevoMapa;
    }

    private <T> ArrayList<T> copiar(List<T> origen) {
        return origen == null ? new ArrayList<>() : new ArrayList<>(origen);
    }

    // IngredienteContado ahora contiene un Ingrediente: el nombre se obtiene a través de él
    private String nombreIngrediente(IngredienteContado ingredienteContado) {
        return ingredienteContado.getIngrediente().getNombre();
    }

    private Ingrediente buscarIngredienteCatalogo(String nombre) throws Exception {
        Ingrediente ingrediente = ingredientesUsuario.get(normalizar(nombre));
        if (ingrediente == null) {
            throw new Exception("El ingrediente no existe en el catálogo.");
        }
        return ingrediente;
    }

    private Utensilio buscarUtensilioCatalogo(String nombre) throws Exception {
        Utensilio utensilio = utensiliosUsuario.get(normalizar(nombre));
        if (utensilio == null) {
            throw new Exception("El utensilio no existe en el catálogo.");
        }
        return utensilio;
    }

    private Etiqueta buscarEtiquetaCatalogo(String nombre) throws Exception {
        Etiqueta etiqueta = etiquetas.get(normalizar(nombre));
        if (etiqueta == null) {
            throw new Exception("La etiqueta no existe en el catálogo.");
        }
        return etiqueta;
    }

    // No se puede eliminar del catálogo un ingrediente que usa alguna receta o el borrador abierto
    private void validarIngredienteSinUso(Ingrediente ingrediente) throws Exception {
        String clave = normalizar(ingrediente.getNombre());
        for (Receta receta : recetas.values()) {
            for (IngredienteContado ingredienteContado : receta.getIngredientes()) {
                if (normalizar(nombreIngrediente(ingredienteContado)).equals(clave)) {
                    throw new Exception("No se puede eliminar el ingrediente porque se usa en la receta \""
                            + receta.getNombre() + "\".");
                }
            }
        }
        if (recetaTemporal != null) {
            for (IngredienteContado ingredienteContado : recetaTemporal.getIngredientes()) {
                if (normalizar(nombreIngrediente(ingredienteContado)).equals(clave)) {
                    throw new Exception("No se puede eliminar el ingrediente porque se usa en la receta que se está editando.");
                }
            }
        }
    }

    // No se puede eliminar del catálogo un utensilio que usa alguna receta o el borrador abierto
    private void validarUtensilioSinUso(Utensilio utensilio) throws Exception {
        String clave = normalizar(utensilio.getNombre());
        for (Receta receta : recetas.values()) {
            for (Utensilio usado : receta.getUtensilios()) {
                if (normalizar(usado.getNombre()).equals(clave)) {
                    throw new Exception("No se puede eliminar el utensilio porque se usa en la receta \""
                            + receta.getNombre() + "\".");
                }
            }
        }
        if (recetaTemporal != null) {
            for (Utensilio usado : recetaTemporal.getUtensilios()) {
                if (normalizar(usado.getNombre()).equals(clave)) {
                    throw new Exception("No se puede eliminar el utensilio porque se usa en la receta que se está editando.");
                }
            }
        }
    }

    private void validarSinRepetidos(List<String> nombres, String elementos) throws Exception {
        Set<String> vistos = new HashSet<>();
        for (String nombre : nombres) {
            if (!vistos.add(normalizar(nombre))) {
                throw new Exception("La receta tiene " + elementos + " repetidos.");
            }
        }
    }

    private void validarDatosReceta(String nombre, Double duracion, Dificultad dificultad, Integer porciones,
                                    List<IngredienteContado> ingredientes, List<Utensilio> utensilios,
                                    String descripcion, List<Etiqueta> etiquetasReceta) throws Exception {
        validarNombre(nombre, "de la receta");
        if (duracion != null && (!Double.isFinite(duracion) || duracion <= 0)) {
            throw new Exception("La duración debe ser un número válido mayor que cero.");
        }
        if (dificultad == null) {
            throw new Exception("La dificultad no puede ser nula.");
        }
        if (porciones != null && porciones <= 0) {
            throw new Exception("Las porciones deben ser mayores que cero.");
        }
        if (ingredientes == null || ingredientes.isEmpty()) {
            throw new Exception("La receta debe tener al menos un ingrediente.");
        }
        List<String> nombresIngredientes = new ArrayList<>();
        for (IngredienteContado ingrediente : ingredientes) {
            if (ingrediente == null || ingrediente.getIngrediente() == null) {
                throw new Exception("La receta contiene un ingrediente nulo.");
            }
            nombresIngredientes.add(nombreIngrediente(ingrediente));
        }
        validarSinRepetidos(nombresIngredientes, "ingredientes");
        if (utensilios == null) {
            throw new Exception("La lista de utensilios no puede ser nula.");
        }
        List<String> nombresUtensilios = new ArrayList<>();
        for (Utensilio utensilio : utensilios) {
            if (utensilio == null) {
                throw new Exception("La receta contiene un utensilio nulo.");
            }
            nombresUtensilios.add(utensilio.getNombre());
        }
        validarSinRepetidos(nombresUtensilios, "utensilios");
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new Exception("La descripción no puede estar vacía.");
        }
        if (etiquetasReceta != null) {
            for (Etiqueta etiqueta : etiquetasReceta) {
                if (etiqueta == null) {
                    throw new Exception("La receta contiene una etiqueta nula.");
                }
                validarNombre(etiqueta.getNombre(), "de la etiqueta");
            }
        }
    }

    // Guarda la etiqueta en el registro (si no estaba) y devuelve la instancia registrada
    private Etiqueta registrarEtiqueta(Etiqueta etiqueta) {
        String clave = normalizar(etiqueta.getNombre());
        Etiqueta registrada = etiquetas.get(clave);
        if (registrada == null) {
            etiquetas.put(clave, etiqueta);
            registrada = etiqueta;
        }
        return registrada;
    }

    // Registra las etiquetas y elimina las repetidas conservando el orden
    private ArrayList<Etiqueta> resolverEtiquetas(List<Etiqueta> lista) {
        Map<String, Etiqueta> unicas = new LinkedHashMap<>();
        if (lista != null) {
            for (Etiqueta etiqueta : lista) {
                Etiqueta registrada = registrarEtiqueta(etiqueta);
                unicas.put(normalizar(registrada.getNombre()), registrada);
            }
        }
        return new ArrayList<>(unicas.values());
    }

    private void validarListaFiltro(ArrayList<Pair<Receta, Integer>> lista) throws Exception {
        if (lista == null) {
            throw new Exception("La lista de recetas a filtrar no puede ser nula.");
        }
    }

    private RecetaTemporal obtenerRecetaTemporal() throws Exception {
        if (recetaTemporal == null) {
            throw new Exception("No hay una receta en edición.");
        }
        return recetaTemporal;
    }

    private String textoDificultad(Dificultad dificultad) {
        switch (dificultad) {
            case FACIL: return "Fácil";
            case MEDIO: return "Medio";
            case DIFICIL: return "Difícil";
            case EXPERTO: return "Experto";
            default: return dificultad.toString();
        }
    }

    // ------------------------------------------------------------------
    // Ingredientes del usuario
    // ------------------------------------------------------------------

    public Ingrediente obtenerIngrediente(Integer posIngrediente) throws Exception {
        return obtenerPorPosicion(ingredientesUsuario, posIngrediente, "del ingrediente");
    }

    public ArrayList<String> verIngredientes() {
        ArrayList<String> resultado = new ArrayList<>();
        for (Ingrediente ingrediente : ingredientesUsuario.values()) {
            resultado.add(ingrediente.getNombre());
        }
        return resultado;
    }

    // Registra el ingrediente como NO disponible (como en la clase Ingrediente)
    public void agregarIngrediente(String nombre) throws Exception {
        validarNombre(nombre, "del ingrediente");
        String clave = normalizar(nombre);
        if (ingredientesUsuario.containsKey(clave)) {
            throw new Exception("Ya existe un ingrediente con ese nombre.");
        }
        Ingrediente ingrediente = new Ingrediente(nombre.trim());
        ingrediente.setDisponible(false);
        ingredientesUsuario.put(clave, ingrediente);
    }

    // Igual que agregarIngrediente: el ingrediente queda registrado como NO disponible
    public Boolean addIngrediente(String nombre) throws Exception {
        agregarIngrediente(nombre);
        return true;
    }

    public Boolean editIngrediente(Integer posIngrediente, String nombre) throws Exception {
        Ingrediente ingrediente = obtenerIngrediente(posIngrediente);
        validarNombre(nombre, "del ingrediente");
        String claveNueva = normalizar(nombre);
        Ingrediente existente = ingredientesUsuario.get(claveNueva);
        if (existente != null && existente != ingrediente) {
            throw new Exception("Ya existe otro ingrediente con ese nombre.");
        }
        ingrediente.setNombre(nombre.trim());
        ingredientesUsuario = reemplazarClave(ingredientesUsuario, ingrediente, claveNueva);
        return true;
    }

    public Boolean deleteIngrediente(Integer posIngrediente) throws Exception {
        Ingrediente ingrediente = obtenerIngrediente(posIngrediente);
        validarIngredienteSinUso(ingrediente);
        ingredientesUsuario.values().remove(ingrediente);
        return true;
    }

    public void ingredienteCambiarDisponibilidad(Integer posIngrediente, Boolean disponible) throws Exception {
        Ingrediente ingrediente = obtenerIngrediente(posIngrediente);
        if (disponible == null) {
            throw new Exception("La disponibilidad no puede ser nula.");
        }
        ingrediente.setDisponible(disponible);
    }

    // Un ingrediente que no está registrado se considera no disponible
    public Boolean isIngredienteDisponible(String nombreIngrediente) {
        Ingrediente ingrediente = ingredientesUsuario.get(normalizar(nombreIngrediente));
        return ingrediente != null && Boolean.TRUE.equals(ingrediente.getDisponible());
    }

    // ------------------------------------------------------------------
    // Utensilios del usuario
    // ------------------------------------------------------------------

    public Utensilio obtenerUtensilio(Integer posUtensilio) throws Exception {
        return obtenerPorPosicion(utensiliosUsuario, posUtensilio, "del utensilio");
    }

    public ArrayList<String> verUtensilios() {
        ArrayList<String> resultado = new ArrayList<>();
        for (Utensilio utensilio : utensiliosUsuario.values()) {
            resultado.add(utensilio.getNombre());
        }
        return resultado;
    }

    // Igual que agregarUtensilio: el utensilio queda registrado como NO disponible (como en la clase Utensilio)
    public Boolean addUtensilio(String nombre) throws Exception {
        agregarUtensilio(nombre);
        return true;
    }

    // Registra el utensilio como NO disponible en la cocina
    public void agregarUtensilio(String nombre) throws Exception {
        validarNombre(nombre, "del utensilio");
        String clave = normalizar(nombre);
        if (utensiliosUsuario.containsKey(clave)) {
            throw new Exception("Ya existe un utensilio con ese nombre.");
        }
        Utensilio utensilio = new Utensilio(nombre.trim());
        utensilio.setDisponible(false);
        utensiliosUsuario.put(clave, utensilio);
    }

    public Boolean editUtensilio(Integer posUtensilio, String nombre) throws Exception {
        Utensilio utensilio = obtenerUtensilio(posUtensilio);
        validarNombre(nombre, "del utensilio");
        String claveNueva = normalizar(nombre);
        Utensilio existente = utensiliosUsuario.get(claveNueva);
        if (existente != null && existente != utensilio) {
            throw new Exception("Ya existe otro utensilio con ese nombre.");
        }
        utensilio.setNombre(nombre.trim());
        utensiliosUsuario = reemplazarClave(utensiliosUsuario, utensilio, claveNueva);
        return true;
    }

    public Boolean deleteUtensilio(Integer posUtensilio) throws Exception {
        Utensilio utensilio = obtenerUtensilio(posUtensilio);
        validarUtensilioSinUso(utensilio);
        utensiliosUsuario.values().remove(utensilio);
        return true;
    }

    public void utensilioCambiarDisponibilidad(Integer posUtensilio, Boolean disponible) throws Exception {
        Utensilio utensilio = obtenerUtensilio(posUtensilio);
        if (disponible == null) {
            throw new Exception("La disponibilidad no puede ser nula.");
        }
        utensilio.setDisponible(disponible);
    }

    // Un utensilio que no está registrado se considera no disponible
    public Boolean isUtensilioDisponible(String nombreUtensilio) {
        Utensilio utensilio = utensiliosUsuario.get(normalizar(nombreUtensilio));
        return utensilio != null && Boolean.TRUE.equals(utensilio.getDisponible());
    }

    // ------------------------------------------------------------------
    // Recetas
    // ------------------------------------------------------------------

    public Receta obtenerReceta(Integer posReceta) throws Exception {
        return obtenerPorPosicion(recetas, posReceta, "de la receta");
    }

    public ArrayList<String> verRecetas() {
        ArrayList<String> resultado = new ArrayList<>();
        for (Receta receta : recetas.values()) {
            resultado.add(receta.getNombre());
        }
        return resultado;
    }

    // Abre un borrador vacío para crear una receta nueva (descarta el borrador anterior, si había)
    public void nuevaRecetaTemporal() {
        recetaTemporal = new RecetaTemporal();
        recetaEnEdicion = null;
    }

    // Abre un borrador con una copia de los datos de la receta indicada (la receta no cambia hasta confirmar)
    public void editarRecetaTemporal(Integer posReceta) throws Exception {
        Receta receta = obtenerReceta(posReceta);
        RecetaTemporal borrador = new RecetaTemporal(receta);
        recetaTemporal = borrador;
        recetaEnEdicion = receta;
    }

    // Guarda los datos simples en el borrador, sin validarlos (se validan al confirmar)
    public void actualizarDatosRecetaTemporal(String nombre, Double duracion, Dificultad dificultad,
                                              Integer porciones, String descripcion) throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        borrador.setNombre(nombre);
        borrador.setDuracion(duracion);
        borrador.setDificultad(dificultad);
        borrador.setPorciones(porciones);
        borrador.setDescripcion(descripcion);
    }

    // Valida el borrador y, si es correcto, crea la receta nueva o modifica la existente.
    // Si algún dato no es válido lanza la excepción y no se toca nada (el borrador sigue abierto).
    // El borrador incluye ingredientes, utensilios, etiquetas e imágenes. Todo se valida antes de modificar.
    public void confirmarRecetaTemporal() throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        validarDatosReceta(borrador.getNombre(), borrador.getDuracion(), borrador.getDificultad(),
                borrador.getPorciones(), borrador.getIngredientes(), borrador.getUtensilios(),
                borrador.getDescripcion(), borrador.getEtiquetas());
        String claveNueva = normalizar(borrador.getNombre());
        Receta existente = recetas.get(claveNueva);
        if (existente != null && existente != recetaEnEdicion) {
            throw new Exception("Ya existe una receta con ese nombre.");
        }
        if (recetaEnEdicion == null) {
            Receta nueva = new Receta(copiar(borrador.getUtensilios()), borrador.getPorciones(),
                    borrador.getNombre().trim(), copiar(borrador.getIngredientes()), borrador.getDuracion(),
                    borrador.getDificultad(), borrador.getDescripcion(), copiar(borrador.getImagenes()),
                    resolverEtiquetas(borrador.getEtiquetas()));
            recetas.put(claveNueva, nueva);
        } else {
            recetaEnEdicion.setNombre(borrador.getNombre().trim());
            recetaEnEdicion.setDuracion(borrador.getDuracion());
            recetaEnEdicion.setDificultad(borrador.getDificultad());
            recetaEnEdicion.setPorciones(borrador.getPorciones());
            recetaEnEdicion.setIngredientes(copiar(borrador.getIngredientes()));
            recetaEnEdicion.setUtensilios(copiar(borrador.getUtensilios()));
            recetaEnEdicion.setDescripcion(borrador.getDescripcion());
            recetaEnEdicion.setEtiquetas(resolverEtiquetas(borrador.getEtiquetas()));
            recetaEnEdicion.setImagenes(copiar(borrador.getImagenes()));
            recetas = reemplazarClave(recetas, recetaEnEdicion, claveNueva);
        }
        cancelarRecetaTemporal();
    }

    // Descarta el borrador sin cambiar ninguna receta
    public void cancelarRecetaTemporal() {
        recetaTemporal = null;
        recetaEnEdicion = null;
    }

    // Devuelve: nombre, duración, dificultad, porciones y descripción del borrador (en ese orden).
    // Los datos que todavía no se han escrito se devuelven como texto vacío.
    public ArrayList<String> verReceta() throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        ArrayList<String> datos = new ArrayList<>();
        datos.add(borrador.getNombre() == null ? "" : borrador.getNombre());
        datos.add(borrador.getDuracion() == null ? "" : String.valueOf(borrador.getDuracion()));
        datos.add(borrador.getDificultad() == null ? "" : textoDificultad(borrador.getDificultad()));
        datos.add(borrador.getPorciones() == null ? "" : String.valueOf(borrador.getPorciones()));
        datos.add(borrador.getDescripcion() == null ? "" : borrador.getDescripcion());
        return datos;
    }

    public Boolean addReceta(String nombre, Double duracion, Dificultad dificultad, Integer porciones,
                             ArrayList<IngredienteContado> ingredientes, ArrayList<Utensilio> utensilios,
                             String descripcion, ArrayList<Etiqueta> etiquetasReceta,
                             ArrayList<String> fotos) throws Exception {
        validarDatosReceta(nombre, duracion, dificultad, porciones, ingredientes, utensilios, descripcion, etiquetasReceta);
        String clave = normalizar(nombre);
        if (recetas.containsKey(clave)) {
            throw new Exception("Ya existe una receta con ese nombre.");
        }
        Receta receta = new Receta(copiar(utensilios), porciones, nombre.trim(), copiar(ingredientes), duracion,
                dificultad, descripcion, copiar(fotos), resolverEtiquetas(etiquetasReceta));
        recetas.put(clave, receta);
        return true;
    }

    public Boolean editReceta(Integer posReceta, String nombre, Double duracion, Dificultad dificultad,
                              Integer porciones, ArrayList<IngredienteContado> ingredientes,
                              ArrayList<Utensilio> utensilios, String descripcion,
                              ArrayList<Etiqueta> etiquetasReceta, ArrayList<String> fotos) throws Exception {
        Receta receta = obtenerReceta(posReceta);
        validarDatosReceta(nombre, duracion, dificultad, porciones, ingredientes, utensilios, descripcion, etiquetasReceta);
        String claveNueva = normalizar(nombre);
        Receta existente = recetas.get(claveNueva);
        if (existente != null && existente != receta) {
            throw new Exception("Ya existe otra receta con ese nombre.");
        }
        receta.setNombre(nombre.trim());
        receta.setDuracion(duracion);
        receta.setDificultad(dificultad);
        receta.setPorciones(porciones);
        receta.setIngredientes(copiar(ingredientes));
        receta.setUtensilios(copiar(utensilios));
        receta.setDescripcion(descripcion);
        receta.setEtiquetas(resolverEtiquetas(etiquetasReceta));
        receta.setImagenes(copiar(fotos));
        recetas = reemplazarClave(recetas, receta, claveNueva);
        return true;
    }

    public Boolean deleteReceta(Integer posReceta) throws Exception {
        Receta receta = obtenerReceta(posReceta);

        List<Etiqueta> etiquetasEliminadas =
                new ArrayList<>(receta.getEtiquetas());

        recetas.values().remove(receta);

        Set<String> etiquetasEnUso = new HashSet<>();

        for (Receta recetaExistente : recetas.values()) {
            for (Etiqueta etiqueta : recetaExistente.getEtiquetas()) {
                etiquetasEnUso.add(normalizar(etiqueta.getNombre()));
            }
        }

        for (Etiqueta etiqueta : etiquetasEliminadas) {
            String nombre = normalizar(etiqueta.getNombre());

            if (!etiquetasEnUso.contains(nombre)) {
                etiquetas.remove(nombre);
            }
        }

        if (receta == recetaEnEdicion) {
            cancelarRecetaTemporal();
        }

        return true;
    }

    // ------------------------------------------------------------------
    // Filtros
    // ------------------------------------------------------------------

    // Devuelve todas las recetas con la cantidad de ingredientes y utensilios que faltan para prepararlas
    // (no registrados o marcados como no disponibles), ordenadas de menos a más faltantes.
    public ArrayList<Pair<Receta, Integer>> filtrarPorIngredientesYutensilios() {
        ArrayList<Pair<Receta, Integer>> resultado = new ArrayList<>();
        for (Receta receta : recetas.values()) {
            int faltantes = 0;
            for (IngredienteContado ingrediente : receta.getIngredientes()) {
                if (!isIngredienteDisponible(nombreIngrediente(ingrediente))) {
                    faltantes++;
                }
            }
            for (Utensilio utensilio : receta.getUtensilios()) {
                if (!isUtensilioDisponible(utensilio.getNombre())) {
                    faltantes++;
                }
            }
            resultado.add(new Pair<>(receta, faltantes));
        }
        resultado.sort((a, b) -> Integer.compare(a.getValue(), b.getValue()));
        return resultado;
    }

    public ArrayList<Pair<Receta, Integer>> filtrarPorDificultad(Dificultad criterio,
                                                                 ArrayList<Pair<Receta, Integer>> lista) throws Exception {
        validarListaFiltro(lista);
        if (criterio == null) {
            throw new Exception("La dificultad no puede ser nula.");
        }
        ArrayList<Pair<Receta, Integer>> resultado = new ArrayList<>();
        for (Pair<Receta, Integer> par : lista) {
            if (par.getKey().getDificultad() == criterio) {
                resultado.add(par);
            }
        }
        return resultado;
    }

    // El criterio es la duración máxima permitida (en las mismas unidades que la duración de la receta)
    public ArrayList<Pair<Receta, Integer>> filtrarPorDuracion(Integer criterio,
                                                               ArrayList<Pair<Receta, Integer>> lista) throws Exception {
        validarListaFiltro(lista);
        if (criterio == null || criterio <= 0) {
            throw new Exception("La duración máxima debe ser mayor que cero.");
        }
        ArrayList<Pair<Receta, Integer>> resultado = new ArrayList<>();
        for (Pair<Receta, Integer> par : lista) {
            Double horas = par.getKey().getDuracion();
            if (horas != null && horas <= criterio) {
                resultado.add(par);
            }
        }
        return resultado;
    }

    // La duración de la receta se almacena en horas. El filtro usa minutos.
    // 0: todas; 1: menos de 30; 2: de 30 a 60 inclusive; 3: más de 60.
    public ArrayList<Pair<Receta, Integer>> filtrarPorRangoDuracion(int criterio,
                                                                    ArrayList<Pair<Receta, Integer>> lista) throws Exception {
        validarListaFiltro(lista);
        if (criterio < 0 || criterio > 3) {
            throw new Exception("El rango de duración no es válido.");
        }
        ArrayList<Pair<Receta, Integer>> resultado = new ArrayList<>();
        for (Pair<Receta, Integer> par : lista) {
            Double horas = par.getKey().getDuracion();
            if (criterio == 0) {
                resultado.add(par);
            } else if (horas != null) {
                double minutos = horas * 60;
                if ((criterio == 1 && minutos < 30) ||
                        (criterio == 2 && minutos >= 30 && minutos <= 60) ||
                        (criterio == 3 && minutos > 60)) {
                    resultado.add(par);
                }
            }
        }
        return resultado;
    }

    // Conserva las recetas que tienen todas las etiquetas indicadas
    public ArrayList<Pair<Receta, Integer>> filtrarPorEtiqueta(ArrayList<Etiqueta> criterio,
                                                               ArrayList<Pair<Receta, Integer>> lista) throws Exception {
        validarListaFiltro(lista);
        if (criterio == null || criterio.isEmpty()) {
            throw new Exception("Debe indicar al menos una etiqueta.");
        }
        Set<String> buscadas = new HashSet<>();
        for (Etiqueta etiqueta : criterio) {
            if (etiqueta == null) {
                throw new Exception("La etiqueta no puede ser nula.");
            }
            buscadas.add(normalizar(etiqueta.getNombre()));
        }
        ArrayList<Pair<Receta, Integer>> resultado = new ArrayList<>();
        for (Pair<Receta, Integer> par : lista) {
            Set<String> delaReceta = new HashSet<>();
            for (Etiqueta etiqueta : par.getKey().getEtiquetas()) {
                delaReceta.add(normalizar(etiqueta.getNombre()));
            }
            if (delaReceta.containsAll(buscadas)) {
                resultado.add(par);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Ingredientes del borrador de receta
    // ------------------------------------------------------------------

    public List<String> getIngredientesReceta() throws Exception {
        List<String> resultado = new ArrayList<>();
        for (IngredienteContado ingrediente : obtenerRecetaTemporal().getIngredientes()) {
            resultado.add(nombreIngrediente(ingrediente));
        }
        return resultado;
    }

    public void agregarIngredienteAReceta(String element) throws Exception {
        agregarIngredienteAReceta(element, CANTIDAD_POR_DEFECTO);
    }

    public void agregarIngredienteAReceta(String element, String cantidad) throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        validarNombre(element, "del ingrediente");
        if (cantidad == null || cantidad.trim().isEmpty()) {
            throw new Exception("La cantidad del ingrediente no puede estar vacía.");
        }
        Ingrediente delCatalogo = buscarIngredienteCatalogo(element);
        for (IngredienteContado ingrediente : borrador.getIngredientes()) {
            if (normalizar(nombreIngrediente(ingrediente)).equals(normalizar(element))) {
                throw new Exception("La receta ya tiene ese ingrediente.");
            }
        }
        // La asociación apunta al ingrediente del catálogo; la cantidad es propia de esta receta
        borrador.getIngredientes().add(new IngredienteContado(delCatalogo, cantidad.trim()));
    }

    public void eliminarIngredienteDeReceta(String element) throws Exception {
        List<IngredienteContado> lista = obtenerRecetaTemporal().getIngredientes();
        for (int i = 0; i < lista.size(); i++) {
            if (normalizar(nombreIngrediente(lista.get(i))).equals(normalizar(element))) {
                lista.remove(i);
                return;
            }
        }
        throw new Exception("La receta no tiene ese ingrediente.");
    }

    public String getCantidadIngredienteReceta(String element) throws Exception {
        for (IngredienteContado ingrediente : obtenerRecetaTemporal().getIngredientes()) {
            if (normalizar(nombreIngrediente(ingrediente)).equals(normalizar(element))) {
                return ingrediente.getCantidad();
            }
        }
        throw new Exception("La receta no tiene ese ingrediente.");
    }

    // ------------------------------------------------------------------
    // Utensilios del borrador de receta
    // ------------------------------------------------------------------

    public List<String> getUtensiliosReceta() throws Exception {
        List<String> resultado = new ArrayList<>();
        for (Utensilio utensilio : obtenerRecetaTemporal().getUtensilios()) {
            resultado.add(utensilio.getNombre());
        }
        return resultado;
    }

    public void agregarUtensilioAReceta(String element) throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        validarNombre(element, "del utensilio");
        Utensilio delCatalogo = buscarUtensilioCatalogo(element);
        for (Utensilio utensilio : borrador.getUtensilios()) {
            if (normalizar(utensilio.getNombre()).equals(normalizar(element))) {
                throw new Exception("La receta ya tiene ese utensilio.");
            }
        }
        borrador.getUtensilios().add(delCatalogo);
    }

    public void eliminarUtensilioDeReceta(String element) throws Exception {
        List<Utensilio> lista = obtenerRecetaTemporal().getUtensilios();
        for (int i = 0; i < lista.size(); i++) {
            if (normalizar(lista.get(i).getNombre()).equals(normalizar(element))) {
                lista.remove(i);
                return;
            }
        }
        throw new Exception("La receta no tiene ese utensilio.");
    }

    // ------------------------------------------------------------------
    // Etiquetas
    // ------------------------------------------------------------------

    // Etiquetas registradas (las que alguna receta ha usado alguna vez)
    public ArrayList<String> verEtiquetas() {
        ArrayList<String> resultado = new ArrayList<>();
        for (Etiqueta etiqueta : etiquetas.values()) {
            resultado.add(etiqueta.getNombre());
        }
        return resultado;
    }

    // Registra la etiqueta para que aparezca en la lista de etiquetas (verEtiquetas)
    public void agregarEtiqueta(String nombre) throws Exception {
        validarNombre(nombre, "de la etiqueta");
        String clave = normalizar(nombre);
        if (etiquetas.containsKey(clave)) {
            throw new Exception("Ya existe una etiqueta con ese nombre.");
        }
        etiquetas.put(clave, new Etiqueta(nombre.trim()));
    }

    // Etiquetas del borrador (sirve tanto al crear como al editar)
    public List<String> getEtiquetasReceta() throws Exception {
        List<String> resultado = new ArrayList<>();
        for (Etiqueta etiqueta : obtenerRecetaTemporal().getEtiquetas()) {
            resultado.add(etiqueta.getNombre());
        }
        return resultado;
    }

    // Asocia al borrador una etiqueta que ya existe en el catálogo
    public void agregarEtiquetaAReceta(String nombre) throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        validarNombre(nombre, "de la etiqueta");
        Etiqueta delCatalogo = buscarEtiquetaCatalogo(nombre);
        for (Etiqueta etiqueta : borrador.getEtiquetas()) {
            if (normalizar(etiqueta.getNombre()).equals(normalizar(nombre))) {
                throw new Exception("La receta ya tiene esa etiqueta.");
            }
        }
        borrador.getEtiquetas().add(delCatalogo);
    }

    // Quita solo la asociación del borrador; la etiqueta sigue en el catálogo
    public void eliminarEtiquetaDeReceta(String nombre) throws Exception {
        List<Etiqueta> lista = obtenerRecetaTemporal().getEtiquetas();
        for (int i = 0; i < lista.size(); i++) {
            if (normalizar(lista.get(i).getNombre()).equals(normalizar(nombre))) {
                lista.remove(i);
                return;
            }
        }
        throw new Exception("La receta no tiene esa etiqueta.");
    }

    public Boolean addEtiquetaReceta(Integer posReceta, Etiqueta etiqueta) throws Exception {
        Receta receta = obtenerReceta(posReceta);
        if (etiqueta == null) {
            throw new Exception("La etiqueta no puede ser nula.");
        }
        validarNombre(etiqueta.getNombre(), "de la etiqueta");
        ArrayList<Etiqueta> lista = copiar(receta.getEtiquetas());
        for (Etiqueta existente : lista) {
            if (normalizar(existente.getNombre()).equals(normalizar(etiqueta.getNombre()))) {
                throw new Exception("La receta ya tiene esa etiqueta.");
            }
        }
        lista.add(registrarEtiqueta(etiqueta));
        receta.setEtiquetas(lista);
        return true;
    }

    public Boolean deleteEtiquetaReceta(Integer posReceta, Integer posEtiqueta) throws Exception {
        Receta receta = obtenerReceta(posReceta);
        ArrayList<Etiqueta> lista = copiar(receta.getEtiquetas());
        validarPosicion(posEtiqueta, lista.size(), "de la etiqueta");
        lista.remove(posEtiqueta.intValue());
        receta.setEtiquetas(lista);
        return true;
    }

    // ------------------------------------------------------------------
    // Imágenes de la receta
    // ------------------------------------------------------------------

    // Rutas de las imágenes del borrador (copia; vacía si no hay)
    public List<String> getImagenesReceta() throws Exception {
        return new ArrayList<>(obtenerRecetaTemporal().getImagenes());
    }

    public void agregarImagenAReceta(String imagen) throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        if (imagen == null || imagen.trim().isEmpty()) {
            throw new Exception("La ruta de la imagen no puede estar vacía.");
        }
        if (borrador.getImagenes().contains(imagen.trim())) {
            throw new Exception("La receta ya tiene esa imagen.");
        }
        borrador.getImagenes().add(imagen.trim());
    }

    // Quita solo la ruta del borrador; no borra el archivo del disco
    public void eliminarImagenDeReceta(String imagen) throws Exception {
        RecetaTemporal borrador = obtenerRecetaTemporal();
        if (imagen == null || !borrador.getImagenes().remove(imagen.trim())) {
            throw new Exception("La receta no tiene esa imagen.");
        }
    }

    public Boolean addImagenReceta(Integer posReceta, String imagen) throws Exception {
        Receta receta = obtenerReceta(posReceta);
        if (imagen == null || imagen.trim().isEmpty()) {
            throw new Exception("La ruta de la imagen no puede estar vacía.");
        }
        ArrayList<String> lista = copiar(receta.getImagenes());
        if (lista.contains(imagen.trim())) {
            throw new Exception("La receta ya tiene esa imagen.");
        }
        lista.add(imagen.trim());
        receta.setImagenes(lista);
        return true;
    }

    public Boolean deleteImagenReceta(Integer posReceta, Integer posImagen) throws Exception {
        Receta receta = obtenerReceta(posReceta);
        ArrayList<String> lista = copiar(receta.getImagenes());
        validarPosicion(posImagen, lista.size(), "de la imagen");
        lista.remove(posImagen.intValue());
        receta.setImagenes(lista);
        return true;
    }

    // ------------------------------------------------------------------
    // Persistencia
    // ------------------------------------------------------------------

    // Guarda catálogos, recetas y etiquetas. El borrador abierto (recetaTemporal) no se guarda.
    public void guardarDatos(String rutaArchivo) throws Exception {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new Exception("La ruta del archivo no es válida.");
        }

        // Se escribe primero en un archivo temporal para no dañar el archivo existente si algo falla
        File destino = new File(rutaArchivo);
        File temporal = new File(rutaArchivo + ".tmp");

        try (ObjectOutputStream salida = new ObjectOutputStream(
                new FileOutputStream(temporal))) {

            salida.writeObject(this);

        } catch (IOException e) {
            temporal.delete();
            throw new Exception("No se pudieron guardar los datos.", e);
        }

        try {
            Files.move(temporal.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            temporal.delete();
            throw new Exception("No se pudieron guardar los datos.", e);
        }
    }

    // Devuelve false si el archivo no existe (primera ejecución). Cualquier borrador abierto se descarta.
    public boolean cargarDatos(String rutaArchivo) throws Exception {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new Exception("La ruta del archivo no es válida.");
        }

        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) {
            return false;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(archivo))) {

            Controladora datos = (Controladora) entrada.readObject();

            if (datos == null || datos.ingredientesUsuario == null
                    || datos.utensiliosUsuario == null || datos.recetas == null
                    || datos.etiquetas == null) {
                throw new Exception("El archivo contiene datos incompletos.");
            }

            ingredientesUsuario = datos.ingredientesUsuario;
            utensiliosUsuario = datos.utensiliosUsuario;
            recetas = datos.recetas;
            etiquetas = datos.etiquetas;
            recetaTemporal = null;
            recetaEnEdicion = null;

            return true;

        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new Exception("No se pudieron cargar los datos.", e);
        }
    }
}
