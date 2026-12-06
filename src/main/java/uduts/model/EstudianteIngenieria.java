package uduts.model;

public class EstudianteIngenieria extends Estudiante {
    public EstudianteIngenieria(String identificacion, String nombre, String password, int saldo, int semestre) {
        super(identificacion, nombre, password, saldo, semestre);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.INGENIERIA; }
}
