package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Internacao implements  Faturavel{
    private final Long codigo;
    private Animal animal;
    private Baia baia;
    private String veterinarioResponsavel;
    private final LocalDate dataEntrada;
    private final LocalTime horaEntrada;
    private LocalDate dataSaida;
    private LocalTime horaSaida;
    private StatusInternacao status;
    private double valorTotalFaturado;

    private final List<ProcedimentoRealizado> procedimentos;

    public Internacao(Animal animal, Baia baia, String veterinarioResponsavel) {
        this.codigo = null;
        this.animal = animal;
        this.baia = baia;
        this.veterinarioResponsavel = veterinarioResponsavel;
        this.dataEntrada = LocalDate.now();
        this.horaEntrada = LocalTime.now();
        this.dataSaida = null;
        this.horaSaida = null;
        this.status = StatusInternacao.ATIVA;
        this.valorTotalFaturado = 0.0;
        this.procedimentos = new ArrayList<>();
    }

    public Internacao(Long codigo, Animal animal, Baia baia, String veterinarioResponsavel, LocalDate dataEntrada, LocalTime horaEntrada, LocalDate dataSaida, LocalTime horaSaida, StatusInternacao status, double valorTotalFaturado) {
        this.codigo = codigo;
        this.animal = animal;
        this.baia = baia;
        this.veterinarioResponsavel = veterinarioResponsavel;
        this.dataEntrada = dataEntrada;
        this.horaEntrada = horaEntrada;
        this.dataSaida = dataSaida;
        this.horaSaida = horaSaida;
        this.status = status;
        this.valorTotalFaturado = valorTotalFaturado;
        this.procedimentos = new ArrayList<ProcedimentoRealizado>();
    }

    public void adicionarProcedimento(ProcedimentoRealizado p){
        procedimentos.add(p);
    }

    public int calcularDiasInternado(){
       LocalDate dataFim;

       if(dataSaida != null){
            dataFim = dataSaida;
       } else{
            dataFim = LocalDate.now();
       }

       long dias = ChronoUnit.DAYS.between(dataEntrada, dataFim);

       if(dias < 1){
            return 1;
       } else {
            return (int)dias;
       }
    }

    @Override
    public double calcularCusto() {
        return calcularDiasInternado() * baia.getTipo().getValorDiariaBase();
    }

    @Override
    public String gerarLinhaFatura() {
        String msg = String.format("Diárias: (%d dia(s) - %s / %s) | Valor: R$ %.2f", calcularDiasInternado(), baia.getTipo(), baia.getIdentificacao(), calcularCusto());
        return msg;
    }

    public String fecharContaHospitalar(StatusInternacao desfecho){
        if(this.status != StatusInternacao.ATIVA){
            throw new IllegalStateException("Essa internação já foi encerrada!");
        }

        if(desfecho == null || desfecho == StatusInternacao.ATIVA){
            throw new IllegalArgumentException("Desfecho inválido para o encerramento!");
        }

        this.status = desfecho;
        this.dataSaida = LocalDate.now();
        this.horaSaida = LocalTime.now();

        List<Faturavel> itensFaturavels = new ArrayList<>();
        itensFaturavels.add(this);
        itensFaturavels.addAll(this.procedimentos);

        this.valorTotalFaturado = 0.0;

        String msg = "===FECHAMENTO DE CONTA HOSPITALAR===\n";
        msg += "Internação " + this.codigo + " | Status: " + this.status + "\n";
        msg += "Animal: " + animal.getNome() + " | Baia: " + baia.getIdentificacao() + "\n";
        msg += "Veterinário: " + this.veterinarioResponsavel + "\n";
        msg += "Entrada: " + this.dataEntrada  + " " + this.horaEntrada + "\n";
        msg += "Saída: " + this.dataSaida + " " + this.horaSaida + "\n";
        msg += "-------------------------------------------------\n ";

        for(Faturavel item: itensFaturavels){
            this.valorTotalFaturado += item.calcularCusto();
            msg += "-> " + item.gerarLinhaFatura() + "\n";
        }

        if(procedimentos.isEmpty()){
            msg += "Nenhum procedimento realizado!" + "\n";
        } 
        
        msg += "-------------------------------------------------\n";
        msg += String.format("Valor total faturado: R$ %.2f", this.valorTotalFaturado);

        return msg;
    }

    public Long getCodigo() {
        return codigo;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Baia getBaia() {
        return baia;
    }

    public String getVeterinarioResponsavel() {
        return veterinarioResponsavel;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public LocalTime getHoraSaida() {
        return horaSaida;
    }

    public StatusInternacao getStatus() {
        return status;
    }

    public double getValorTotalFaturado() {
        return valorTotalFaturado;
    }

    public List<ProcedimentoRealizado> getProcedimentos() {
        return procedimentos;
    }
}
