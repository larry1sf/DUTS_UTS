package uduts.persistence;

import uduts.model.Estudiante;
import uduts.model.Evento;
import uduts.model.TipoTransaccion;
import uduts.model.TipoUsuario;
import uduts.model.Transaccion;
import uduts.model.Usuario;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Lee y escribe los datos en archivos de texto (UTF-8, columnas separadas por '|').
 * Si encuentra líneas inválidas guarda una copia .bak antes de que se sobrescriba el archivo.
 */
public class ArchivoDatos {
    private static final Charset UTF8 = StandardCharsets.UTF_8;
    private static final String SEP = "|";
    private static final String SEP_REGEX = "\\|";

    private final Path archivoUsuarios;
    private final Path archivoEventos;
    private final Path archivoTransacciones;
    private final List<String> avisos = new ArrayList<>();

    public ArchivoDatos() {
        this(Paths.get(""));
    }

    public ArchivoDatos(Path carpeta) {
        this.archivoUsuarios = carpeta.resolve("usuarios.txt");
        this.archivoEventos = carpeta.resolve("eventos.txt");
        this.archivoTransacciones = carpeta.resolve("transacciones.txt");
    }

    /** Mensajes para mostrar al usuario (líneas ignoradas, copias de seguridad...). */
    public List<String> getAvisos() { return Collections.unmodifiableList(avisos); }

    // ---------------------------------------------------------------- usuarios

    // Formato: TIPO|id|nombre|password|saldo|semestre|nota1|nota2|nota3  ("-" = sin nota)
    public List<Usuario> cargarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        int invalidas = 0;
        for (String linea : leerLineas(archivoUsuarios)) {
            if (linea.trim().isEmpty()) continue;
            try {
                lista.add(parsearUsuario(linea));
            } catch (RuntimeException ex) {
                invalidas++;
            }
        }
        avisarInvalidas(archivoUsuarios, invalidas);
        return lista;
    }

    private Usuario parsearUsuario(String linea) {
        String[] p = linea.split(SEP_REGEX, -1);
        if (p.length < 9) throw new IllegalArgumentException("Faltan columnas");
        TipoUsuario tipo = TipoUsuario.valueOf(p[0].trim());
        int saldo = Integer.parseInt(p[4].trim());
        int semestre = tipo.esEstudiante() ? Integer.parseInt(p[5].trim()) : 0;
        Usuario u = tipo.crear(p[1], p[2], p[3], saldo, semestre);
        if (u instanceof Estudiante) {
            ((Estudiante) u).setNotas(leerNota(p[6]), leerNota(p[7]), leerNota(p[8]));
        }
        return u;
    }

    public void guardarUsuarios(Collection<Usuario> usuarios) {
        List<String> lineas = new ArrayList<>();
        for (Usuario u : usuarios) {
            String semestre = "";
            String n1 = "-", n2 = "-", n3 = "-";
            if (u instanceof Estudiante) {
                Estudiante e = (Estudiante) u;
                semestre = String.valueOf(e.getSemestre());
                n1 = escribirNota(e.getNota1());
                n2 = escribirNota(e.getNota2());
                n3 = escribirNota(e.getNota3());
            }
            lineas.add(String.join(SEP, u.getTipo().name(), u.getIdentificacion(), u.getNombre(),
                    u.getPassword(), String.valueOf(u.getSaldoDuts()), semestre, n1, n2, n3));
        }
        escribir(archivoUsuarios, lineas);
    }

    private static double leerNota(String texto) {
        String t = texto.trim();
        return (t.isEmpty() || t.equals("-")) ? Double.NaN : Double.parseDouble(t);
    }

    private static String escribirNota(double nota) {
        return Double.isNaN(nota) ? "-" : String.format(Locale.US, "%.2f", nota);
    }

    // ----------------------------------------------------------------- eventos

    // Formato: id|titulo|descripcion|fecha|lugar|recompensa|cupo|creador|inscrito1,inscrito2
    public List<Evento> cargarEventos() {
        List<Evento> lista = new ArrayList<>();
        int invalidas = 0;
        for (String linea : leerLineas(archivoEventos)) {
            if (linea.trim().isEmpty()) continue;
            try {
                String[] p = linea.split(SEP_REGEX, -1);
                if (p.length < 9) throw new IllegalArgumentException("Faltan columnas");
                Evento e = new Evento(p[0], p[1], p[2], LocalDate.parse(p[3].trim()), p[4],
                        Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()), p[7]);
                if (!p[8].trim().isEmpty()) {
                    e.cargarInscritos(Arrays.asList(p[8].trim().split(",")));
                }
                lista.add(e);
            } catch (RuntimeException ex) {
                invalidas++;
            }
        }
        avisarInvalidas(archivoEventos, invalidas);
        return lista;
    }

    public void guardarEventos(Collection<Evento> eventos) {
        List<String> lineas = new ArrayList<>();
        for (Evento e : eventos) {
            lineas.add(String.join(SEP, e.getId(), limpiar(e.getTitulo()), limpiar(e.getDescripcion()),
                    e.getFecha().toString(), limpiar(e.getLugar()), String.valueOf(e.getRecompensaDuts()),
                    String.valueOf(e.getCupo()), e.getCreadorId() == null ? "" : e.getCreadorId(),
                    String.join(",", e.getInscritos())));
        }
        escribir(archivoEventos, lineas);
    }

    // ------------------------------------------------------------ transacciones

    // Formato: idUsuario|TIPO|monto|fecha|descripcion
    public List<Transaccion> cargarTransacciones() {
        List<Transaccion> lista = new ArrayList<>();
        int invalidas = 0;
        for (String linea : leerLineas(archivoTransacciones)) {
            if (linea.trim().isEmpty()) continue;
            try {
                String[] p = linea.split(SEP_REGEX, -1);
                if (p.length < 5) throw new IllegalArgumentException("Faltan columnas");
                lista.add(new Transaccion(p[0], TipoTransaccion.valueOf(p[1].trim()),
                        Integer.parseInt(p[2].trim()), LocalDateTime.parse(p[3].trim()), p[4]));
            } catch (RuntimeException ex) {
                invalidas++;
            }
        }
        avisarInvalidas(archivoTransacciones, invalidas);
        return lista;
    }

    public void guardarTransacciones(Collection<Transaccion> transacciones) {
        List<String> lineas = new ArrayList<>();
        for (Transaccion t : transacciones) {
            lineas.add(String.join(SEP, t.getIdUsuario(), t.getTipo().name(), String.valueOf(t.getMonto()),
                    t.getFecha().toString(), limpiar(t.getDescripcion())));
        }
        escribir(archivoTransacciones, lineas);
    }

    // ----------------------------------------------------------------- utilidades

    private static String limpiar(String texto) {
        return texto.replace("|", "/").replace("\r", " ").replace("\n", " ");
    }

    private List<String> leerLineas(Path archivo) {
        if (!Files.exists(archivo)) return Collections.emptyList();
        try {
            List<String> lineas = new ArrayList<>(Files.readAllLines(archivo, UTF8));
            if (!lineas.isEmpty() && lineas.get(0).startsWith("\uFEFF")) {
                lineas.set(0, lineas.get(0).substring(1)); // BOM que agregan algunos editores
            }
            return lineas;
        } catch (IOException ex) {
            // Si no se puede leer NO se sigue: guardar después borraría el archivo.
            throw new UncheckedIOException("No se pudo leer " + archivo.getFileName(), ex);
        }
    }

    private void escribir(Path destino, List<String> lineas) {
        Path temporal = destino.resolveSibling(destino.getFileName() + ".tmp");
        try {
            Files.write(temporal, lineas, UTF8);
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo guardar " + destino.getFileName(), ex);
        }
    }

    private void avisarInvalidas(Path archivo, int cantidad) {
        if (cantidad == 0) return;
        String nombre = archivo.getFileName().toString();
        try {
            Files.copy(archivo, archivo.resolveSibling(nombre + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            avisos.add("Se ignoraron " + cantidad + " línea(s) inválida(s) de " + nombre
                    + ". Copia del archivo original: " + nombre + ".bak");
        } catch (IOException ex) {
            avisos.add("Se ignoraron " + cantidad + " línea(s) inválida(s) de " + nombre
                    + " y no se pudo crear la copia de seguridad.");
        }
    }
}
