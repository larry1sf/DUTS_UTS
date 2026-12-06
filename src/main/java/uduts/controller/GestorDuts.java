package uduts.controller;

import uduts.model.Estudiante;
import uduts.model.Evento;
import uduts.model.Periodo;
import uduts.model.Rector;
import uduts.model.TipoTransaccion;
import uduts.model.TipoUsuario;
import uduts.model.Transaccion;
import uduts.model.Usuario;
import uduts.persistence.ArchivoDatos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reglas de negocio de la plataforma. Los errores se avisan con IllegalArgument/IllegalStateException. */
public class GestorDuts {
    public static final int TAMANO_RANKING = 17;
    public static final int BONO_REGISTRO = 1000;
    public static final int META_DUTS = 70000;
    /** Código que se pide para registrarse como decano, rector o coordinador. */
    public static final String CODIGO_DIRECTIVOS = "UTS-ADMIN";

    private final ArchivoDatos archivo;
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final List<Evento> eventos = new ArrayList<>();
    private final List<Transaccion> transacciones = new ArrayList<>();

    public GestorDuts() {
        this(new ArchivoDatos());
    }

    public GestorDuts(ArchivoDatos archivo) {
        this.archivo = archivo;
        for (Usuario u : archivo.cargarUsuarios()) {
            usuarios.put(u.getIdentificacion(), u);
        }
        eventos.addAll(archivo.cargarEventos());
        transacciones.addAll(archivo.cargarTransacciones());
        if (usuarios.isEmpty()) {
            Usuario admin = new Rector("123", "Admin UTS", "admin", 15000);
            usuarios.put(admin.getIdentificacion(), admin);
            guardarUsuarios();
        }
    }

    public List<String> getAvisos() { return archivo.getAvisos(); }

    // ------------------------------------------------------------------ usuarios

    public Usuario login(String id, String pass) {
        Usuario u = usuarios.get(id);
        return (u != null && u.autenticar(pass)) ? u : null;
    }

    public boolean existeIdentificacion(String id) { return usuarios.containsKey(id); }

    public Usuario registrar(TipoUsuario tipo, String id, String nombre, String pass,
                             int semestre, String codigo) {
        if (!tipo.esEstudiante() && !CODIGO_DIRECTIVOS.equals(codigo)) {
            throw new IllegalArgumentException("Código institucional incorrecto para registrarse como " + tipo);
        }
        Usuario nuevo = tipo.crear(id, nombre, pass, 0, semestre); // valida los datos
        if (usuarios.containsKey(nuevo.getIdentificacion())) {
            throw new IllegalArgumentException("Ya existe un usuario con esa identificación");
        }
        usuarios.put(nuevo.getIdentificacion(), nuevo);
        if (tipo.esEstudiante()) {
            nuevo.depositar(BONO_REGISTRO);
            anotar(nuevo, TipoTransaccion.RECARGA, BONO_REGISTRO, "Bono de bienvenida");
        }
        guardarUsuarios();
        guardarTransacciones();
        return nuevo;
    }

    // --------------------------------------------------------------------- DUTS

    public void transferir(Usuario origen, String idDestino, int monto) {
        Usuario destino = usuarios.get(idDestino);
        if (destino == null) {
            throw new IllegalArgumentException("No existe un usuario con esa identificación");
        }
        if (destino == origen) {
            throw new IllegalArgumentException("No puedes transferirte a ti mismo");
        }
        origen.retirar(monto);
        try {
            destino.depositar(monto);
        } catch (RuntimeException ex) {
            origen.depositar(monto); // se devuelve el dinero si el destino no lo puede recibir
            throw ex;
        }
        anotar(origen, TipoTransaccion.TRANSFERENCIA_ENVIADA, monto, "Para " + destino.getNombre());
        anotar(destino, TipoTransaccion.TRANSFERENCIA_RECIBIDA, monto, "De " + origen.getNombre());
        guardarUsuarios();
        guardarTransacciones();
    }

    public void asignarDuts(Usuario autor, String idDestino, int monto, String motivo) {
        exigirAdministrador(autor);
        Usuario destino = buscarExistente(idDestino);
        destino.depositar(monto);
        anotar(destino, TipoTransaccion.RECARGA, monto, "Asignado por " + autor.getNombre() + ": " + motivo);
        guardarUsuarios();
        guardarTransacciones();
    }

    public void descontarDuts(Usuario autor, String idDestino, int monto, String motivo) {
        exigirAdministrador(autor);
        Usuario destino = buscarExistente(idDestino);
        destino.retirar(monto);
        anotar(destino, TipoTransaccion.DESCUENTO, monto, "Descontado por " + autor.getNombre() + ": " + motivo);
        guardarUsuarios();
        guardarTransacciones();
    }

    /** Movimientos del usuario, del más reciente al más antiguo. */
    public List<Transaccion> historial(Usuario u) {
        List<Transaccion> mias = new ArrayList<>();
        for (Transaccion t : transacciones) {
            if (t.getIdUsuario().equals(u.getIdentificacion())) mias.add(t);
        }
        Collections.reverse(mias);
        return mias;
    }

    /**
     * DUTS ganados en promedio por periodo (semana, mes, semestre o año): total de ingresos
     * dividido entre los periodos transcurridos desde su primer movimiento (mínimo uno).
     */
    public double promedioGanado(Usuario u, Periodo periodo) {
        List<Transaccion> mias = historial(u);
        if (mias.isEmpty()) return 0;
        long ingresos = 0;
        LocalDateTime primera = mias.get(0).getFecha();
        for (Transaccion t : mias) {
            if (t.esIngreso()) ingresos += t.getMonto();
            if (t.getFecha().isBefore(primera)) primera = t.getFecha();
        }
        long dias = Math.max(1, ChronoUnit.DAYS.between(primera.toLocalDate(), LocalDate.now()) + 1);
        double periodos = Math.max(1.0, dias / (double) periodo.getDias());
        return ingresos / periodos;
    }

    // ------------------------------------------------------------------- ranking

    private List<Estudiante> estudiantesOrdenados() {
        List<Estudiante> lista = new ArrayList<>();
        for (Usuario u : usuarios.values()) {
            if (u instanceof Estudiante) lista.add((Estudiante) u);
        }
        lista.sort(Comparator.comparingInt(Estudiante::getSaldoDuts).reversed()
                .thenComparing(Estudiante::getNombre));
        return lista;
    }

    /** Los 17 estudiantes con más DUTS, de mayor a menor. */
    public List<Estudiante> obtenerRanking() {
        List<Estudiante> todos = estudiantesOrdenados();
        return new ArrayList<>(todos.subList(0, Math.min(TAMANO_RANKING, todos.size())));
    }

    /** Posición (1, 2, 3...) en el ranking de estudiantes, o -1 si no es estudiante. */
    public int obtenerPosicion(Usuario u) {
        int i = 1;
        for (Estudiante e : estudiantesOrdenados()) {
            if (e == u) return i;
            i++;
        }
        return -1;
    }

    public void guardarNotas(Estudiante est, double n1, double n2, double n3) {
        est.setNotas(n1, n2, n3);
        guardarUsuarios();
    }

    // ------------------------------------------------------------------- eventos

    /** Eventos ordenados por fecha. */
    public List<Evento> getEventos() {
        List<Evento> copia = new ArrayList<>(eventos);
        copia.sort(Comparator.comparing(Evento::getFecha).thenComparing(Evento::getId));
        return copia;
    }

    public Evento crearEvento(Usuario autor, String titulo, String descripcion, LocalDate fecha,
                              String lugar, int recompensa, int cupo) {
        exigirAdministrador(autor);
        Evento ev = new Evento(siguienteIdEvento(), titulo, descripcion, fecha, lugar,
                recompensa, cupo, autor.getIdentificacion());
        eventos.add(ev);
        guardarEventos();
        return ev;
    }

    public void actualizarEvento(Usuario autor, Evento ev, String titulo, String descripcion,
                                 LocalDate fecha, String lugar, int recompensa, int cupo) {
        exigirAdministrador(autor);
        ev.actualizar(titulo, descripcion, fecha, lugar, recompensa, cupo);
        guardarEventos();
    }

    public void eliminarEvento(Usuario autor, Evento ev) {
        exigirAdministrador(autor);
        eventos.remove(ev);
        guardarEventos();
    }

    /** Inscribe al usuario y le da la recompensa en DUTS del evento. */
    public void inscribir(Usuario u, Evento ev) {
        ev.inscribir(u.getIdentificacion());
        int recompensa = ev.getRecompensaDuts();
        if (recompensa > 0) {
            try {
                u.depositar(recompensa);
            } catch (RuntimeException ex) {
                ev.darDeBaja(u.getIdentificacion());
                throw ex;
            }
            anotar(u, TipoTransaccion.RECOMPENSA_EVENTO, recompensa, "Inscripción a: " + ev.getTitulo());
            guardarUsuarios();
            guardarTransacciones();
        }
        guardarEventos();
    }

    /** Da de baja al usuario y le descuenta la recompensa que recibió al inscribirse. */
    public void darDeBaja(Usuario u, Evento ev) {
        if (!ev.estaInscrito(u.getIdentificacion())) {
            throw new IllegalStateException("No estás inscrito en este evento");
        }
        int recompensa = ev.getRecompensaDuts();
        if (recompensa > 0) {
            if (u.getSaldoDuts() < recompensa) {
                throw new IllegalStateException("No puedes darte de baja: ya gastaste los "
                        + recompensa + " DUTS de la recompensa");
            }
            u.retirar(recompensa);
            anotar(u, TipoTransaccion.DEVOLUCION_EVENTO, recompensa, "Baja de: " + ev.getTitulo());
            guardarUsuarios();
            guardarTransacciones();
        }
        ev.darDeBaja(u.getIdentificacion());
        guardarEventos();
    }

    // ------------------------------------------------------------------ privados

    private Usuario buscarExistente(String id) {
        Usuario u = usuarios.get(id);
        if (u == null) {
            throw new IllegalArgumentException("No existe un usuario con esa identificación");
        }
        return u;
    }

    private static void exigirAdministrador(Usuario autor) {
        if (autor == null || !autor.puedeAdministrar()) {
            throw new IllegalStateException("No tienes permiso para esta acción");
        }
    }

    private String siguienteIdEvento() {
        int max = 0;
        for (Evento e : eventos) {
            try {
                max = Math.max(max, Integer.parseInt(e.getId().replaceAll("\\D", "")));
            } catch (NumberFormatException ex) {
                // id sin número: se ignora
            }
        }
        return String.format("EV-%03d", max + 1);
    }

    private void anotar(Usuario u, TipoTransaccion tipo, int monto, String descripcion) {
        transacciones.add(new Transaccion(u.getIdentificacion(), tipo, monto, LocalDateTime.now(), descripcion));
    }

    private void guardarUsuarios() { archivo.guardarUsuarios(usuarios.values()); }
    private void guardarEventos() { archivo.guardarEventos(eventos); }
    private void guardarTransacciones() { archivo.guardarTransacciones(transacciones); }
}
