package uduts.model;

/** Contrato de cualquier cuenta que maneje DUTS (dinero digital UTS). */
public interface PlataformaFinanciera {
    int getSaldoDuts();

    void depositar(int monto);

    void retirar(int monto);

    /** Texto del perfil; cada tipo de usuario lo arma a su manera (polimorfismo). */
    String getPerfil();
}
