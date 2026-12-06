package uduts.model;

public abstract class Usuario implements PlataformaFinanciera {
    private final String identificacion;
    private String nombre;
    private String password;
    private int saldoDuts;

    protected Usuario(String identificacion, String nombre, String password, int saldoDuts) {
        this.identificacion = validarId(identificacion);
        setNombre(nombre);
        setPassword(password);
        if (saldoDuts < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo");
        }
        this.saldoDuts = saldoDuts;
    }

    public abstract TipoUsuario getTipo();

    /** Solo los directivos gestionan eventos y asignan DUTS. */
    public boolean puedeAdministrar() { return false; }

    public String getIdentificacion() { return identificacion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = validarTexto(nombre, "El nombre").trim(); }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = validarTexto(password, "La contraseña"); }

    public boolean autenticar(String pass) { return password.equals(pass); }

    @Override
    public int getSaldoDuts() { return saldoDuts; }

    @Override
    public void depositar(int monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }
        if ((long) saldoDuts + monto > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("El saldo superaría el máximo permitido");
        }
        saldoDuts += monto;
    }

    @Override
    public void retirar(int monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }
        if (monto > saldoDuts) {
            throw new IllegalStateException("Saldo insuficiente");
        }
        saldoDuts -= monto;
    }

    @Override
    public String getPerfil() {
        return "Nombre: " + nombre
                + "\nIdentificación: " + identificacion
                + "\nTipo: " + getTipo()
                + "\nSaldo: " + saldoDuts + " DUTS";
    }

    /** Los datos se guardan separados por '|', así que ese carácter y los saltos de línea no se permiten. */
    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }
        if (valor.contains("|") || valor.contains("\n") || valor.contains("\r")) {
            throw new IllegalArgumentException(campo + " no puede contener '|' ni saltos de línea");
        }
        return valor;
    }

    private static String validarId(String id) {
        String limpio = validarTexto(id, "La identificación").trim();
        if (limpio.contains(",")) {
            throw new IllegalArgumentException("La identificación no puede contener comas");
        }
        return limpio;
    }
}
