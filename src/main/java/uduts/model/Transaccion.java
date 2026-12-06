package uduts.model;

import java.time.LocalDateTime;

/** Movimiento de DUTS de un usuario. El monto siempre es positivo; el tipo dice si entra o sale. */
public class Transaccion {
    private final String idUsuario;
    private final TipoTransaccion tipo;
    private final int monto;
    private final LocalDateTime fecha;
    private final String descripcion;

    public Transaccion(String idUsuario, TipoTransaccion tipo, int monto, LocalDateTime fecha, String descripcion) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }
        this.idUsuario = idUsuario;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion == null ? "" : descripcion;
    }

    public String getIdUsuario() { return idUsuario; }
    public TipoTransaccion getTipo() { return tipo; }
    public int getMonto() { return monto; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public boolean esIngreso() { return tipo.esIngreso(); }
}
