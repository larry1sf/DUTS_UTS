package uduts.model;

public class Coordinador extends Directivo {
    public Coordinador(String identificacion, String nombre, String password, int saldo) {
        super(identificacion, nombre, password, saldo);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.COORDINADOR; }
}
