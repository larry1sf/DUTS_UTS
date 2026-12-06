package uduts.model;

public class Rector extends Directivo {
    public Rector(String identificacion, String nombre, String password, int saldo) {
        super(identificacion, nombre, password, saldo);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.RECTOR; }
}
