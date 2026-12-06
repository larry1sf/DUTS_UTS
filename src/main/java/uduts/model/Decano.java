package uduts.model;

public class Decano extends Directivo {
    public Decano(String identificacion, String nombre, String password, int saldo) {
        super(identificacion, nombre, password, saldo);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.DECANO; }
}
