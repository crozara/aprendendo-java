package dao;

import java.sql.Connection;
import java.sql.SQLException;

import dao.exception.AcessoBancoException;

public class DAOFactory implements AutoCloseable{
    private Connection conexao;

    public void abrirConexao(){
        conexao = ConexaoFactory.getConexao();
    }

    private void validarConexao(){
        try {
            if(conexao == null || conexao.isClosed()){
                throw new AcessoBancoException("Conexão com o banco não está aberta!");
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao validar conexão!", e);
        }
    }

    public void iniciarTransacao(){
        validarConexao();
        try {
            conexao.setAutoCommit(false);
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao iniciar transação!", e);
        }
    }

    public void finalizarTransacao(){
        validarConexao();
        try {
            conexao.commit();
            conexao.setAutoCommit(true);
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao finalizar transação!", e);
        }
    }

    public void abortarTransacao(){
        validarConexao();
        try {
            conexao.rollback();
            conexao.setAutoCommit(true);
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao abortar transação!", e);
        }
    }

    public void mostrarErro(String msg, Exception e){
        System.err.println("=====ERRO=====");
        System.err.println(msg);
        if(e != null){
            System.err.println("Causa: " + e.getMessage());
        }
    }

    @Override
    public void close(){
        try {
            if(conexao != null && conexao.isClosed() == false){
                conexao.close();
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao fechar conexão!", e);
        }
    }

    public AnimalDAO criarAnimalDAO(){
        validarConexao();
        return new AnimalDAO(conexao);
    }
    
    public BaiaDAO criarBaiaDAO(){
        validarConexao();
        return new BaiaDAO(conexao);
    }

    public InternacaoDAO criarInternacaoDAO(){
        validarConexao();
        return new InternacaoDAO(conexao);
    }
}
