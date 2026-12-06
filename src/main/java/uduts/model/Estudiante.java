package uduts.model;

public abstract class Estudiante extends Usuario {

    // Porcentajes de cada corte (30% - 30% - 40%)
    public static final double PESO_CORTE1 = 0.30;
    public static final double PESO_CORTE2 = 0.30;
    public static final double PESO_CORTE3 = 0.40;
    public static final double NOTA_MIN = 0.0;
    public static final double NOTA_MAX = 5.0;
    public static final double NOTA_APROBATORIA = 3.0;
    /** 2.95 ya se redondea a 3.0 en el acta, por eso aprueba. */
    private static final double UMBRAL_APROBACION = NOTA_APROBATORIA - 0.05;
    private static final double EPSILON = 1e-9;

    private int semestre;
    // NaN significa "corte todavía sin nota"
    private double nota1 = Double.NaN;
    private double nota2 = Double.NaN;
    private double nota3 = Double.NaN;

    protected Estudiante(String identificacion, String nombre, String password, int saldoInicial, int semestre) {
        super(identificacion, nombre, password, saldoInicial);
        setSemestre(semestre);
    }

    public int getSemestreMin() { return getTipo().getSemestreMin(); }

    public int getSemestreMax() { return getTipo().getSemestreMax(); }

    public int getSemestre() { return semestre; }

    /** El semestre debe estar dentro del rango del programa (ej: tecnólogo del 7 al 10). */
    public void setSemestre(int semestre) {
        if (semestre < getSemestreMin() || semestre > getSemestreMax()) {
            throw new IllegalArgumentException("El semestre debe estar entre "
                    + getSemestreMin() + " y " + getSemestreMax());
        }
        this.semestre = semestre;
    }

    public double getNota1() { return nota1; }
    public double getNota2() { return nota2; }
    public double getNota3() { return nota3; }

    /** Cada nota puede ser NaN (sin calificar) o un valor entre 0 y 5. */
    public void setNotas(double n1, double n2, double n3) {
        if (!Double.isNaN(n1)) validarNota(n1);
        if (!Double.isNaN(n2)) validarNota(n2);
        if (!Double.isNaN(n3)) validarNota(n3);
        this.nota1 = n1;
        this.nota2 = n2;
        this.nota3 = n3;
    }

    /** Valida una nota digitada; NaN no es una nota válida. */
    public static void validarNota(double nota) {
        if (Double.isNaN(nota) || nota < NOTA_MIN || nota > NOTA_MAX) {
            throw new IllegalArgumentException("Las notas deben estar entre "
                    + NOTA_MIN + " y " + NOTA_MAX);
        }
    }

    /** Nota definitiva = 30% corte 1 + 30% corte 2 + 40% corte 3; NaN si falta algún corte. */
    public double calcularNotaDefinitiva() {
        return calcularDefinitiva(nota1, nota2, nota3);
    }

    public static double calcularDefinitiva(double n1, double n2, double n3) {
        return n1 * PESO_CORTE1 + n2 * PESO_CORTE2 + n3 * PESO_CORTE3;
    }

    /** Nota (a una décima) que se necesita en el corte 3 para que la definitiva redondee a 3.0. */
    public static double notaNecesariaCorte3(double n1, double n2) {
        double acumulado = n1 * PESO_CORTE1 + n2 * PESO_CORTE2;
        double necesaria = (UMBRAL_APROBACION - acumulado) / PESO_CORTE3;
        necesaria = Math.ceil(necesaria * 10 - EPSILON) / 10.0;
        return Math.max(0.0, necesaria);
    }

    public boolean aprobo() {
        double definitiva = calcularNotaDefinitiva();
        return !Double.isNaN(definitiva) && definitiva >= UMBRAL_APROBACION - EPSILON;
    }

    @Override
    public String getPerfil() {
        String perfil = super.getPerfil() + "\nSemestre: " + semestre + " de " + getSemestreMax();
        double definitiva = calcularNotaDefinitiva();
        if (!Double.isNaN(definitiva)) {
            perfil += "\nDefinitiva: " + String.format("%.1f", definitiva) + (aprobo() ? " (aprobado)" : " (reprobado)");
        }
        return perfil;
    }
}
