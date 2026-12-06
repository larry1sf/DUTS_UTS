package uduts.model;

public class EstudianteTecnologo extends Estudiante {
    public EstudianteTecnologo(String identificacion, String nombre, String password, int saldo, int semestre) {
        super(identificacion, nombre, password, saldo, semestre);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.TECNOLOGO; }
}
