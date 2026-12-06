package uduts.model;

public class EstudiantePosgrado extends Estudiante {
    public EstudiantePosgrado(String identificacion, String nombre, String password, int saldo, int semestre) {
        super(identificacion, nombre, password, saldo, semestre);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.POSGRADO; }
}
