package modelo;

import java.time.LocalDateTime;

public class ProcedimentoRealizado implements Faturavel {
    private final Long codigo;
    private final double valorBase;
    private final double fatorAnimal;
    private TipoProcedimento tipo;
    private String descricao;
    private LocalDateTime dataHora;

    public ProcedimentoRealizado(double valorBase, double fatorAnimal, TipoProcedimento tipo, String descricao, LocalDateTime dataHora) {
        this.codigo = null;
        this.valorBase = valorBase;
        this.fatorAnimal = fatorAnimal;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataHora = dataHora;
    }

    public ProcedimentoRealizado(Long codigo, double valorBase, double fatorAnimal, TipoProcedimento tipo, String descricao, LocalDateTime dataHora) {
        this.codigo = codigo;
        this.valorBase = valorBase;
        this.fatorAnimal = fatorAnimal;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataHora = dataHora;
    }

    public Long getCodigo() {
        return codigo;
    }

    public double getValorBase() {
        return valorBase;
    }

    public double getFatorAnimal() {
        return fatorAnimal;
    }

    public TipoProcedimento getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    @Override
    public double calcularCusto() {
        return (valorBase * fatorAnimal) + tipo.getTaxaInsumosFixa();
    }

    @Override
    public String gerarLinhaFatura() {
        String msg = String.format("[%s] %s - %s | Valor: R$ %.2f", dataHora, tipo, descricao, calcularCusto());
        return msg;
    }
}
