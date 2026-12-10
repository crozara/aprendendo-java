package modelo;

public class Baia {
    private final Long codigo;
    private String identificacao;
    private TipoBaia tipo;
    private boolean ocupada;
    private SituacaoCadastro situacao;

    public Baia(String identificacao, TipoBaia tipo) {
        this.codigo = null;
        this.identificacao = identificacao;
        this.tipo = tipo;
        this.ocupada = false;
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Baia(Long codigo, String identificacao, TipoBaia tipo, boolean ocupada, SituacaoCadastro situacao) {
        this.codigo = codigo;
        this.identificacao = identificacao;
        this.tipo = tipo;
        this.ocupada = ocupada;
        this.situacao = situacao;
    }

    public void ocupar(){
        this.ocupada = true;
    }

    public void liberar(){
        this.ocupada = false;
    }

    public void inativar(){
        this.situacao = SituacaoCadastro.INATIVO;
    }

    public Long getCodigo() {
        return codigo;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public TipoBaia getTipo() {
        return tipo;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    public SituacaoCadastro getSituacao() {
        return situacao;
    }    

    public void atualizarCadastro(String identificacao, TipoBaia tipo){
        this.identificacao = identificacao;
        this.tipo = tipo;
    }
}
