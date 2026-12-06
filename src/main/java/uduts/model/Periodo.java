package uduts.model;

/** Periodos para calcular el promedio de DUTS ganados. */
public enum Periodo {
    SEMANA("semana", 7),
    MES("mes", 30),
    SEMESTRE("semestre", 182),
    ANIO("año", 365);

    private final String etiqueta;
    private final int dias;

    Periodo(String etiqueta, int dias) {
        this.etiqueta = etiqueta;
        this.dias = dias;
    }

    public int getDias() { return dias; }

    @Override
    public String toString() { return etiqueta; }
}
