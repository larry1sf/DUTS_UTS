package uduts.model;

public enum TipoTransaccion {
    RECARGA(true, "Asignación"),
    TRANSFERENCIA_RECIBIDA(true, "Transferencia recibida"),
    RECOMPENSA_EVENTO(true, "Recompensa de evento"),
    TRANSFERENCIA_ENVIADA(false, "Transferencia enviada"),
    DESCUENTO(false, "Descuento"),
    DEVOLUCION_EVENTO(false, "Baja de evento");

    private final boolean ingreso;
    private final String etiqueta;

    TipoTransaccion(boolean ingreso, String etiqueta) {
        this.ingreso = ingreso;
        this.etiqueta = etiqueta;
    }

    public boolean esIngreso() { return ingreso; }

    @Override
    public String toString() { return etiqueta; }
}
