package uduts.model;

public class EstudianteTecnico extends Estudiante {
    public EstudianteTecnico(String identificacion, String nombre, String password, int saldo, int semestre) {
        super(identificacion, nombre, password, saldo, semestre);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.TECNICO; }
}
