package uduts.model;

/** Tipos de usuario de la plataforma y cuántos semestres tiene cada programa. */
public enum TipoUsuario {
    TECNICO("Estudiante técnico", 1, 4),
    TECNOLOGO("Estudiante tecnólogo", 1, 6),
    INGENIERIA("Estudiante de ingeniería", 7, 10),
    POSGRADO("Estudiante de posgrado", 1, 4),
    VIRTUAL("Estudiante virtual", 1, 8),
    DECANO("Decano", 0, 0),
    RECTOR("Rector", 0, 0),
    COORDINADOR("Coordinador", 0, 0);

    private final String etiqueta;
    private final int semestreMin;
    private final int semestreMax;

    TipoUsuario(String etiqueta, int semestreMin, int semestreMax) {
        this.etiqueta = etiqueta;
        this.semestreMin = semestreMin;
        this.semestreMax = semestreMax;
    }

    /** 0 para los usuarios que no cursan semestres (directivos). */
    public int getSemestreMin() { return semestreMin; }

    public int getSemestreMax() { return semestreMax; }

    public boolean esEstudiante() { return semestreMax > 0; }

    /** Tipos que se ofrecen en el formulario de registro (técnico y virtual quedaron fuera). */
    public boolean seRegistra() { return this != TECNICO && this != VIRTUAL; }

    /** Fábrica: crea la subclase de Usuario que corresponde a este tipo. */
    public Usuario crear(String id, String nombre, String pass, int saldo, int semestre) {
        switch (this) {
            case TECNICO:      return new EstudianteTecnico(id, nombre, pass, saldo, semestre);
            case TECNOLOGO:    return new EstudianteTecnologo(id, nombre, pass, saldo, semestre);
            case INGENIERIA:   return new EstudianteIngenieria(id, nombre, pass, saldo, semestre);
            case POSGRADO:     return new EstudiantePosgrado(id, nombre, pass, saldo, semestre);
            case VIRTUAL:      return new EstudianteVirtual(id, nombre, pass, saldo, semestre);
            case DECANO:       return new Decano(id, nombre, pass, saldo);
            case RECTOR:       return new Rector(id, nombre, pass, saldo);
            case COORDINADOR:  return new Coordinador(id, nombre, pass, saldo);
            default: throw new IllegalStateException("Tipo no soportado: " + this);
        }
    }

    @Override
    public String toString() { return etiqueta; }
}
