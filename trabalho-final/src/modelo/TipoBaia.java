package modelo;

public enum TipoBaia {
    COMUM(120.0),
    ISOLAMENTO(250.0),
    UTI(450.0);

    private final double valorDiariaBase;

    private TipoBaia(double valorDiariaBase) {
        this.valorDiariaBase = valorDiariaBase;
    }

    public double getValorDiariaBase() {
        return valorDiariaBase;
    }
}
