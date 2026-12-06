package uduts.model;

/** Usuarios con permisos de administración: crean eventos y asignan DUTS. */
public abstract class Directivo extends Usuario {

    protected Directivo(String identificacion, String nombre, String password, int saldo) {
        super(identificacion, nombre, password, saldo);
    }

    @Override
    public boolean puedeAdministrar() { return true; }

    @Override
    public String getPerfil() {
        return super.getPerfil() + "\nPermisos: gestionar eventos y asignar DUTS";
    }
}
