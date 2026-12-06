package uduts.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Novedad con fecha, lugar y cupo limitado a la que los usuarios se pueden inscribir. */
public class Evento extends Novedad {
    private LocalDate fecha;
    private String lugar;
    private int cupo;
    private final String creadorId;
    private final List<String> inscritos = new ArrayList<>();

    public Evento(String id, String titulo, String descripcion, LocalDate fecha, String lugar,
                  int recompensaDuts, int cupo, String creadorId) {
        super(id, titulo, descripcion, recompensaDuts);
        validar(fecha, lugar, cupo);
        this.fecha = fecha;
        this.lugar = lugar.trim();
        this.cupo = cupo;
        this.creadorId = creadorId;
    }

    private static void validar(LocalDate fecha, String lugar, int cupo) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        if (lugar == null || lugar.trim().isEmpty()) {
            throw new IllegalArgumentException("El lugar es obligatorio");
        }
        if (cupo < 1) {
            throw new IllegalArgumentException("El cupo debe ser de al menos 1");
        }
    }

    public LocalDate getFecha() { return fecha; }
    public String getLugar() { return lugar; }
    public int getCupo() { return cupo; }
    public String getCreadorId() { return creadorId; }
    public List<String> getInscritos() { return Collections.unmodifiableList(inscritos); }
    public boolean estaInscrito(String idUsuario) { return inscritos.contains(idUsuario); }
    public int getCuposDisponibles() { return cupo - inscritos.size(); }

    /** Cambia todos los datos a la vez; si algo no es válido no se modifica nada. */
    public void actualizar(String titulo, String descripcion, LocalDate fecha, String lugar,
                           int recompensaDuts, int cupo) {
        new Evento(getId(), titulo, descripcion, fecha, lugar, recompensaDuts, cupo, creadorId); // valida
        if (cupo < inscritos.size()) {
            throw new IllegalArgumentException("El cupo no puede ser menor a los " + inscritos.size() + " inscritos");
        }
        if (recompensaDuts != getRecompensaDuts() && !inscritos.isEmpty()) {
            throw new IllegalStateException("No se puede cambiar la recompensa si ya hay inscritos");
        }
        setTitulo(titulo);
        setDescripcion(descripcion);
        setRecompensaDuts(recompensaDuts);
        this.fecha = fecha;
        this.lugar = lugar.trim();
        this.cupo = cupo;
    }

    public void inscribir(String idUsuario) {
        if (estaInscrito(idUsuario)) {
            throw new IllegalStateException("Ya estás inscrito en este evento");
        }
        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalStateException("El evento ya finalizó");
        }
        if (getCuposDisponibles() <= 0) {
            throw new IllegalStateException("El evento no tiene cupos disponibles");
        }
        inscritos.add(idUsuario);
    }

    public void darDeBaja(String idUsuario) {
        if (!inscritos.remove(idUsuario)) {
            throw new IllegalStateException("No estás inscrito en este evento");
        }
    }

    /** Restaura los inscritos al cargar desde el archivo (sin validar cupo ni fecha). */
    public void cargarInscritos(Collection<String> ids) {
        inscritos.clear();
        inscritos.addAll(ids);
    }

    @Override
    public String getResumen() {
        return super.getResumen() + " - " + fecha + " - " + lugar;
    }
}
