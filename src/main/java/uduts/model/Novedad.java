package uduts.model;

/** Anuncio institucional que puede dar una recompensa en DUTS. Los eventos son un tipo de novedad. */
public class Novedad {
    private final String id;
    private String titulo;
    private String descripcion;
    private int recompensaDuts;

    public Novedad(String id, String titulo, String descripcion, int recompensaDuts) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador es obligatorio");
        }
        this.id = id.trim();
        setTitulo(titulo);
        setDescripcion(descripcion);
        setRecompensaDuts(recompensaDuts);
    }

    public String getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        this.titulo = titulo.trim();
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null ? "" : descripcion.trim();
    }

    public int getRecompensaDuts() { return recompensaDuts; }
    public void setRecompensaDuts(int recompensaDuts) {
        if (recompensaDuts < 0) {
            throw new IllegalArgumentException("La recompensa no puede ser negativa");
        }
        this.recompensaDuts = recompensaDuts;
    }

    public String getResumen() {
        return titulo + (recompensaDuts > 0 ? " (+" + recompensaDuts + " DUTS)" : "");
    }
}
