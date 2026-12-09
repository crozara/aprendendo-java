package dao;

import java.sql.Connection;
import java.sql.SQLException;

import dao.exception.AcessoBancoException;

public class DAOFactory implements AutoCloseable{
    private Connection conexao;

    public void abrirConexao(){
        conexao = ConexaoFactory.getConexao();
    }

    public void iniciarTransacao(){
        try {
            conexao.setAutoCommit(false);
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao iniciar transação!", e);
        }
    }

    public void finalizarTransacao(){
        try {
            conexao.commit();
            conexao.setAutoCommit(true);
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao finalizar transação!", e);
        }
    }

    public void abortarTransacao(){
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
    
}
