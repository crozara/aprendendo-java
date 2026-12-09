package modelo;

public class Animal {
    private final Long codigo;
    private String nome;
    private String nomeTutor;
    private String cpfTutor;
    private EspeciePorte especiePorte;
    private String contatoTutor;
    private SituacaoCadastro situacao;

    public Animal(Long codigo, String nome, String nomeTutor, String cpfTutor, EspeciePorte especiePorte, String contatoTutor) {
        this.codigo = codigo;
        this.nome = nome;
        this.nomeTutor = nomeTutor;
        this.cpfTutor = cpfTutor;
        this.especiePorte = especiePorte;
        this.contatoTutor = contatoTutor;
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Animal(Long codigo, String nome, String nomeTutor, String cpfTutor, EspeciePorte especiePorte,
            String contatoTutor, SituacaoCadastro situacao) {
        this.codigo = codigo;
        this.nome = nome;
        this.nomeTutor = nomeTutor;
        this.cpfTutor = cpfTutor;
        this.especiePorte = especiePorte;
        this.contatoTutor = contatoTutor;
        this.situacao = situacao;
    }

    public void inativar(){
        situacao = SituacaoCadastro.INATIVO;
    }

    public Long getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getNomeTutor() {
        return nomeTutor;
    }

    public String getCpfTutor() {
        return cpfTutor;
    }

    public EspeciePorte getEspeciePorte() {
        return especiePorte;
    }

    public String getContatoTutor() {
        return contatoTutor;
    }

    public SituacaoCadastro getSituacao() {
        return situacao;
    }

    public void atualizarCadastro(String nome, String nomeTutor, String cpfTutor, EspeciePorte especiePorte, String contatoTutor){
        this.nome = nome;
        this.nomeTutor = nomeTutor;
        this.cpfTutor = cpfTutor;
        this.especiePorte = especiePorte;
        this.contatoTutor = contatoTutor;
    }
}
