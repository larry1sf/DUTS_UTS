package uduts.model;

public class EstudianteVirtual extends Estudiante {
    public EstudianteVirtual(String identificacion, String nombre, String password, int saldo, int semestre) {
        super(identificacion, nombre, password, saldo, semestre);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.VIRTUAL; }
}
